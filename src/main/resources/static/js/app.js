const $ = (selector, root = document) => root.querySelector(selector);
const roleSelect = $("#role");
const actorInput = $("#actor-id");
const feedback = $("#feedback");
let teachers = [];
let companies = [];
let feedbackTimer;

actorInput.value = sessionStorage.getItem("stage-actor-id") || "";
roleSelect.value = sessionStorage.getItem("stage-role") || "admin";

function element(tag, text, className) {
    const item = document.createElement(tag);
    if (text !== undefined && text !== null) item.textContent = text;
    if (className) item.className = className;
    return item;
}

function button(text, action, className = "button button-light button-small", data = {}) {
    const item = element("button", text, className);
    item.type = "button";
    item.dataset.action = action;
    Object.entries(data).forEach(([key, value]) => item.dataset[key] = value);
    return item;
}

function labelText(name, value) {
    const p = element("p");
    p.append(element("strong", `${name} : `), document.createTextNode(value || "—"));
    return p;
}

function statusBadge(value) {
    const badge = element("span", (value || "INCONNU").replaceAll("_", " "), "status");
    badge.classList.add(`status-${(value || "").toLowerCase().replaceAll("_", "-")}`);
    return badge;
}

function showFeedback(message, error = false) {
    clearTimeout(feedbackTimer);
    feedback.textContent = message;
    feedback.classList.toggle("error", error);
    feedback.hidden = false;
    feedbackTimer = setTimeout(() => feedback.hidden = true, 6500);
}

async function api(path, options = {}) {
    const headers = new Headers(options.headers || {});
    if (options.body !== undefined) headers.set("Content-Type", "application/json");
    let response;
    try {
        response = await fetch(path, { ...options, headers });
    } catch {
        throw new Error("Impossible de joindre l’API. Vérifiez que l’application Spring Boot est démarrée.");
    }
    if (response.status === 204) return null;
    const type = response.headers.get("content-type") || "";
    const body = type.includes("application/json") ? await response.json() : await response.text();
    if (!response.ok) {
        const message = typeof body === "object" && body !== null
            ? [body.message, ...Object.values(body.fieldErrors || {})].filter(Boolean).join(" ")
            : body || `La requête a échoué (${response.status}).`;
        throw new Error(message);
    }
    return body;
}

function setLoading(container, message = "Chargement…") {
    container.replaceChildren(element("div", message, "empty-state"));
}

function emptyState(container, message) {
    container.replaceChildren(element("div", message, "empty-state"));
}

function formPayload(form) {
    return Object.fromEntries(new FormData(form).entries());
}

function actorId() {
    const id = Number(actorInput.value);
    if (!Number.isInteger(id) || id < 1) throw new Error("Saisissez un identifiant valide avant de continuer.");
    return id;
}

function stageCard(stage, action, extraActions = []) {
    const card = element("article", undefined, "item-card");
    const top = element("div", undefined, "item-top");
    const title = element("div");
    title.append(element("h3", stage.sujet), element("p", `${stage.etudiantNom} · ${stage.entrepriseNom}`));
    top.append(title, statusBadge(stage.statut));
    card.append(top);
    card.append(labelText("Période", `${stage.dateDebut || "—"} → ${stage.dateFin || "—"}`));
    if (stage.encadrantNom) card.append(labelText("Encadrant", stage.encadrantNom));
    const actions = element("div", undefined, "item-actions");
    if (action) {
        actions.append(button("Consulter le suivi", action, "button button-light button-small",
            { stageId: stage.id }));
    }
    extraActions.forEach(actionButton => actions.append(actionButton));
    card.append(actions);
    return card;
}

async function loadStats() {
    const container = $("#stats");
    if (roleSelect.value !== "admin") {
        container.hidden = true;
        return;
    }
    container.hidden = false;
    try {
        const data = await api("/api/statistiques");
        const values = [
            ["Stages au total", data.nombreTotalStages],
            ["Sans encadrant", data.nombrePropositionsSansEncadrant],
            ["Stages en retard", data.nombreStagesEnRetard],
            ["Étapes validées", `${Number(data.tauxEtapesValidees || 0).toFixed(1)} %`]
        ];
        container.replaceChildren(...values.map(([label, value]) => {
            const card = element("article", undefined, "stat-card");
            card.append(element("span", label), element("strong", value));
            return card;
        }));
    } catch (error) {
        container.replaceChildren();
        showFeedback(error.message, true);
    }
}

async function loadCompanies() {
    companies = await api("/api/entreprises");
    const select = $("#company-select");
    select.replaceChildren(new Option("Choisir une entreprise", ""));
    companies.forEach(company => select.add(new Option(company.raisonSociale, company.id)));
}

async function loadAdmin() {
    await loadStats();
    const proposalList = $("#proposal-list");
    setLoading(proposalList);
    try {
        const [proposals, teacherList, companyList] = await Promise.all([
            api("/api/stages/propositions"),
            api("/api/enseignants"),
            api("/api/entreprises")
        ]);
        teachers = teacherList;
        companies = companyList;
        $("#proposal-count").textContent = proposals.length;
        if (!proposals.length) {
            emptyState(proposalList, "Aucune proposition en attente d’affectation.");
            return;
        }
        proposalList.replaceChildren(...proposals.map(stage => {
            const card = stageCard(stage, null);
            const select = element("select");
            select.setAttribute("aria-label", `Encadrant pour ${stage.sujet}`);
            select.add(new Option("Choisir un encadrant", ""));
            teachers.forEach(teacher => select.add(new Option(
                `${teacher.prenom} ${teacher.nom}`, teacher.id)));
            const assign = button("Affecter", "assign-teacher", "button button-primary button-small",
                { stageId: stage.id });
            assign.disabled = teachers.length === 0;
            const row = element("div", undefined, "inline-form");
            row.append(select, assign);
            card.append(row);
            return card;
        }));
    } catch (error) {
        emptyState(proposalList, "Les propositions ne peuvent pas être chargées.");
        showFeedback(error.message, true);
    }
}

async function loadStudent() {
    const id = actorId();
    const activeContainer = $("#student-stage");
    const historyContainer = $("#student-history");
    const form = $("#stage-form");
    setLoading(activeContainer);
    setLoading(historyContainer);
    try {
        const [active, history] = await Promise.all([
            api(`/api/stages/etudiant/${id}/actif`),
            api(`/api/stages/etudiant/${id}/historique`)
        ]);
        form.hidden = Boolean(active);
        if (active) {
            activeContainer.replaceChildren(stageCard(active, "open-student-stage"));
        } else {
            emptyState(activeContainer, "Aucun stage actif. Vous pouvez proposer un stage.");
        }
        const archived = history.filter(stage => !active || stage.id !== active.id);
        if (!archived.length) {
            emptyState(historyContainer, "Aucun stage antérieur.");
        } else {
            historyContainer.replaceChildren(...archived.map(stage =>
                stageCard(stage, "open-student-stage")));
        }
        await loadCompanies();
    } catch (error) {
        emptyState(activeContainer, "Le stage actif ne peut pas être chargé.");
        emptyState(historyContainer, "L’historique ne peut pas être chargé.");
        showFeedback(error.message, true);
    }
}

async function loadTeacher() {
    const id = actorId();
    const list = $("#teacher-stages");
    setLoading(list);
    setLoading($("#upcoming-meetings"));
    try {
        const [stages, meetings] = await Promise.all([
            api(`/api/stages/enseignant/${id}`),
            api(`/api/enseignants/${id}/reunions-a-venir`)
        ]);
        if (!stages.length) emptyState(list, "Aucun stage n’est actuellement associé à cet encadrant.");
        else list.replaceChildren(...stages.map(stage => stageCard(stage, "open-teacher-stage")));
        renderMeetings($("#upcoming-meetings"), meetings);
    } catch (error) {
        emptyState(list, "Les stages encadrés ne peuvent pas être chargés.");
        emptyState($("#upcoming-meetings"), "Les réunions ne peuvent pas être chargées.");
        showFeedback(error.message, true);
    }
}

function renderMeetings(container, meetings) {
    const heading = container.querySelector("h3");
    if (!meetings.length) {
        const message = element("div", "Aucune réunion à venir.", "empty-state");
        container.replaceChildren(...(heading ? [heading, message] : [message]));
        return;
    }
    const cards = meetings.map(meeting => {
        const card = element("article", undefined, "item-card");
        card.append(element("h3", meeting.ordreDuJour),
            element("p", `${meeting.dateReunion?.replace("T", " ") || "Date à définir"} · ${meeting.modeReunion}`),
            element("p", meeting.lieuOuLien || "Lieu ou lien non précisé"),
            button("Ouvrir le stage", "open-teacher-stage", "button button-light button-small",
                { stageId: meeting.stageId }));
        return card;
    });
    container.replaceChildren(...(heading ? [heading, ...cards] : cards));
}

async function loadView() {
    const role = roleSelect.value;
    $("#admin-panel").hidden = role !== "admin";
    $("#student-panel").hidden = role !== "student";
    $("#teacher-panel").hidden = role !== "teacher";
    const titles = {
        admin: ["Vue d'ensemble", "Pilotez les stages, les affectations et le suivi pédagogique."],
        student: ["Mon espace étudiant", "Proposez votre stage et suivez votre progression."],
        teacher: ["Espace encadrant", "Consultez les stages et accompagnez les étudiants."]
    };
    $("#welcome-title").textContent = titles[role][0];
    $("#welcome-copy").textContent = titles[role][1];
    if (role === "admin") return loadAdmin();
    $("#stats").hidden = true;
    if (role === "student") return loadStudent();
    return loadTeacher();
}

async function renderStudentDetails(stageId) {
    const panel = $("#student-details");
    panel.hidden = false;
    panel.dataset.stageId = stageId;
    setLoading(panel);
    try {
        const [stage, steps, declarations, deliverables, observations, meetings] = await Promise.all([
            api(`/api/stages/${stageId}`),
            api(`/api/stages/${stageId}/etapes`),
            api(`/api/stages/${stageId}/declarations`),
            api(`/api/stages/${stageId}/livrables`),
            api(`/api/stages/${stageId}/observations`),
            api(`/api/stages/${stageId}/reunions`)
        ]);
        const heading = element("div", undefined, "panel-heading");
        const title = element("div");
        title.append(element("p", "SUIVI DU STAGE", "eyebrow"), element("h2", stage.sujet));
        heading.append(title, statusBadge(stage.statut));
        const grid = element("div", undefined, "detail-grid");
        const stepBlock = detailBlock("Étapes de progression");
        steps.forEach(step => {
            const row = element("article", undefined, "item-card");
            row.append(element("div", undefined, "item-top"));
            row.firstChild.append(element("h3", `${step.ordre}. ${step.typeEtape.replaceAll("_", " ")}`),
                statusBadge(step.statut));
            if (step.commentaireEncadrant) row.append(element("p", step.commentaireEncadrant));
            if (["A_FAIRE", "A_REVOIR"].includes(step.statut) && stage.statut === "EN_COURS") {
                row.append(button("Soumettre cette étape", "submit-step",
                    "button button-primary button-small", { stepId: step.id, stageId }));
            }
            stepBlock.append(row);
        });
        const declarationBlock = detailBlock("Déclarations d’avancement");
        if (declarations.length) declarations.forEach(item => {
            const row = element("article", undefined, "item-card");
            row.append(element("h3", `${item.pourcentageAvancement} %`),
                element("p", item.description),
                element("p", formatDate(item.dateDeclaration)));
            declarationBlock.append(row);
        });
        if (stage.statut === "EN_COURS") declarationBlock.append(declarationForm(stageId));
        const deliverableBlock = detailBlock("Livrables");
        if (deliverables.length) deliverables.forEach(item => {
            const row = element("article", undefined, "item-card");
            row.append(element("h3", item.titre), element("p", item.description),
                element("p", item.etapeType ? `Étape : ${item.etapeType}` : "Livrable général"));
            const link = element("a", "Ouvrir le livrable");
            link.href = item.lien;
            link.target = "_blank";
            link.rel = "noopener noreferrer";
            row.append(link);
            if (stage.statut === "EN_COURS") row.append(button("Supprimer", "delete-deliverable",
                "button button-danger button-small", { deliverableId: item.id, stageId }));
            deliverableBlock.append(row);
        });
        if (stage.statut === "EN_COURS") deliverableBlock.append(deliverableForm(stageId, steps));
        const observationBlock = detailBlock("Retours de l’encadrant");
        if (observations.length) observations.forEach(item => {
            const row = element("article", undefined, "item-card");
            row.append(element("h3", item.typeObservation), element("p", item.contenu),
                element("p", `${item.auteurNom} · ${formatDate(item.dateObservation)}`));
            observationBlock.append(row);
        });
        else observationBlock.append(element("p", "Aucun retour pour ce stage."));
        const meetingBlock = detailBlock("Réunions de suivi");
        renderMeetings(meetingBlock, meetings);
        grid.append(stepBlock, declarationBlock, deliverableBlock, observationBlock);
        panel.replaceChildren(heading, grid, meetingBlock);
        panel.scrollIntoView({ behavior: "smooth", block: "start" });
    } catch (error) {
        emptyState(panel, error.message);
        showFeedback(error.message, true);
    }
}

function detailBlock(title) {
    const block = element("section", undefined, "detail-block");
    block.append(element("h3", title));
    return block;
}

function declarationForm(stageId) {
    const form = element("form", undefined, "inline-form");
    form.dataset.form = "declaration";
    form.dataset.stageId = stageId;
    form.append(
        makeField("Avancement (%)", "pourcentageAvancement", "number", { min: 0, max: 100, required: true }),
        makeField("Description", "description", "text", { maxlength: 1000, required: true }),
        submitButton("Déclarer l’avancement")
    );
    return form;
}

function deliverableForm(stageId, steps) {
    const form = element("form", undefined, "inline-form");
    form.dataset.form = "deliverable";
    form.dataset.stageId = stageId;
    form.append(makeField("Titre", "titre", "text", { maxlength: 100, required: true }),
        makeField("Lien HTTP(S)", "lien", "url", { maxlength: 500, required: true }),
        makeField("Description", "description", "text", { maxlength: 500 }));
    const wrapper = element("label", "Étape (facultatif)");
    const select = element("select");
    select.name = "etapeId";
    select.add(new Option("Livrable général", ""));
    steps.filter(step => step.statut !== "VALIDEE").forEach(step =>
        select.add(new Option(`${step.ordre}. ${step.typeEtape}`, step.id)));
    wrapper.append(select);
    form.append(wrapper, submitButton("Déposer le livrable"));
    return form;
}

function makeField(labelTextValue, name, type, attributes = {}) {
    const label = element("label", labelTextValue);
    const input = element("input");
    input.name = name;
    input.type = type;
    Object.entries(attributes).forEach(([key, value]) => input.setAttribute(key, value));
    label.append(input);
    return label;
}

function submitButton(text) {
    const submit = element("button", text, "button button-primary button-small");
    submit.type = "submit";
    return submit;
}

async function renderTeacherDetails(stageId) {
    const panel = $("#teacher-details");
    panel.dataset.stageId = stageId;
    setLoading(panel);
    try {
        const [stage, steps, meetings, observations] = await Promise.all([
            api(`/api/stages/${stageId}`),
            api(`/api/stages/${stageId}/etapes`),
            api(`/api/stages/${stageId}/reunions`),
            api(`/api/stages/${stageId}/observations`)
        ]);
        const heading = element("div", undefined, "panel-heading");
        const title = element("div");
        title.append(element("p", "SUIVI DU STAGE", "eyebrow"),
            element("h2", stage.sujet),
            element("p", `${stage.etudiantNom} · ${stage.entrepriseNom}`));
        heading.append(title, statusBadge(stage.statut));
        const stepBlock = detailBlock("Étapes à valider");
        steps.forEach(step => {
            const row = element("article", undefined, "item-card");
            const top = element("div", undefined, "item-top");
            top.append(element("h3", `${step.ordre}. ${step.typeEtape.replaceAll("_", " ")}`),
                statusBadge(step.statut));
            row.append(top);
            if (step.commentaireEncadrant) row.append(element("p", step.commentaireEncadrant));
            if (step.statut === "SOUMISE") {
                const form = element("form", undefined, "inline-form");
                form.dataset.form = "step-decision";
                form.dataset.stepId = step.id;
                form.append(makeField("Commentaire", "commentaire", "text", { maxlength: 500 }),
                    decisionButton("Valider", "validate-step"),
                    decisionButton("Demander une révision", "request-revision", true));
                row.append(form);
            }
            stepBlock.append(row);
        });
        if (!steps.length) stepBlock.append(element("p", "Aucune étape définie."));
        if (stage.statut === "TERMINE") {
            stepBlock.append(button("Valider le stage", "validate-stage",
                "button button-success button-small", { stageId }));
        }
        const observationBlock = detailBlock("Observations et recommandations");
        observations.forEach(item => {
            const row = element("article", undefined, "item-card");
            row.append(element("h3", item.typeObservation), element("p", item.contenu),
                element("p", formatDate(item.dateObservation)));
            observationBlock.append(row);
        });
        const observationForm = element("form", undefined, "inline-form");
        observationForm.dataset.form = "observation";
        observationForm.dataset.stageId = stageId;
        const kindLabel = element("label", "Type de retour");
        const kind = element("select");
        kind.name = "typeObservation";
        kind.add(new Option("Observation", "OBSERVATION"));
        kind.add(new Option("Recommandation", "RECOMMANDATION"));
        kindLabel.append(kind);
        observationForm.append(kindLabel,
            makeField("Votre retour", "contenu", "text", { maxlength: 2000, required: true }),
            submitButton("Publier"));
        observationBlock.append(observationForm);
        const meetingBlock = detailBlock("Réunions");
        renderMeetings(meetingBlock, meetings);
        const meetingForm = element("form", undefined, "inline-form");
        meetingForm.dataset.form = "meeting";
        meetingForm.dataset.stageId = stageId;
        const modeLabel = element("label", "Modalité");
        const mode = element("select");
        mode.name = "modeReunion";
        mode.add(new Option("Présentiel", "PRESENTIEL"));
        mode.add(new Option("À distance", "DISTANCIEL"));
        modeLabel.append(mode);
        meetingForm.append(
            makeField("Date et heure", "dateReunion", "datetime-local", { required: true }),
            modeLabel,
            makeField("Lieu ou lien", "lieuOuLien", "text", { maxlength: 200 }),
            makeField("Ordre du jour", "ordreDuJour", "text", { maxlength: 500, required: true }),
            submitButton("Planifier la réunion"));
        meetingBlock.append(meetingForm);
        panel.replaceChildren(heading, stepBlock, observationBlock, meetingBlock);
        panel.scrollIntoView({ behavior: "smooth", block: "start" });
    } catch (error) {
        emptyState(panel, error.message);
        showFeedback(error.message, true);
    }
}

function decisionButton(text, action, secondary = false) {
    const item = button(text, action, secondary
        ? "button button-danger button-small"
        : "button button-success button-small");
    item.type = "button";
    return item;
}

function formatDate(value) {
    if (!value) return "Date non renseignée";
    const date = new Date(value);
    return Number.isNaN(date.getTime()) ? value : date.toLocaleString("fr-FR");
}

async function submitProfile(form) {
    const endpoints = {
        "student-form": ["/api/etudiants", "Étudiant ajouté."],
        "teacher-form": ["/api/enseignants", "Enseignant ajouté."],
        "company-form": ["/api/entreprises", "Entreprise ajoutée."]
    };
    const [url, message] = endpoints[form.id];
    const created = await api(url, { method: "POST", body: JSON.stringify(formPayload(form)) });
    form.reset();
    showFeedback(`${message} Identifiant : ${created.id}.`);
    await loadAdmin();
}

document.addEventListener("click", async event => {
    const tab = event.target.closest("[data-form-tab]");
    if (tab) {
        document.querySelectorAll(".tab").forEach(item =>
            item.classList.toggle("active", item === tab));
        document.querySelectorAll(".profile-form").forEach(form =>
            form.hidden = form.id !== tab.dataset.formTab);
        return;
    }
    const actionButton = event.target.closest("[data-action]");
    if (!actionButton) return;
    const { action, stageId } = actionButton.dataset;
    try {
        if (action === "assign-teacher") {
            const teacherId = $(".inline-form select", actionButton.parentElement).value;
            if (!teacherId) throw new Error("Choisissez un encadrant avant de confirmer.");
            await api(`/api/stages/${stageId}/encadrant`, {
                method: "PUT", body: JSON.stringify({ enseignantId: Number(teacherId) })
            });
            showFeedback("Encadrant affecté au stage.");
            await loadAdmin();
        } else if (action === "open-student-stage") {
            await renderStudentDetails(stageId);
        } else if (action === "open-teacher-stage") {
            await renderTeacherDetails(stageId);
        } else if (action === "submit-step") {
            await api(`/api/etapes/${actionButton.dataset.stepId}/soumission?etudiantId=${actorId()}`,
                { method: "PUT" });
            showFeedback("Étape soumise à l’encadrant.");
            await renderStudentDetails(stageId);
            await loadStudent();
        } else if (action === "delete-deliverable") {
            await api(`/api/livrables/${actionButton.dataset.deliverableId}?etudiantId=${actorId()}`,
                { method: "DELETE" });
            showFeedback("Livrable supprimé.");
            await renderStudentDetails(stageId);
        } else if (action === "validate-step" || action === "request-revision") {
            const form = actionButton.closest("form");
            const decision = action === "validate-step" ? "validation" : "revision";
            await api(`/api/etapes/${form.dataset.stepId}/${decision}?enseignantId=${actorId()}`, {
                method: "PUT",
                body: JSON.stringify({ commentaire: form.elements.commentaire.value })
            });
            showFeedback(action === "validate-step" ? "Étape validée." : "Révision demandée.");
            await renderTeacherDetails(stageIdFromPanel(actionButton));
            await loadTeacher();
        } else if (action === "validate-stage") {
            await api(`/api/stages/${stageId}/validation?enseignantId=${actorId()}`, { method: "PUT" });
            showFeedback("Stage validé.");
            await renderTeacherDetails(stageId);
            await loadTeacher();
        }
    } catch (error) {
        showFeedback(error.message, true);
    }
});

function stageIdFromPanel(item) {
    return item.closest(".details-panel")?.dataset.stageId;
}

document.addEventListener("submit", async event => {
    const form = event.target;
    event.preventDefault();
    try {
        if (form.matches(".profile-form")) {
            await submitProfile(form);
        } else if (form.id === "stage-form") {
            const data = formPayload(form);
            const entrepriseId = data.entrepriseId;
            delete data.entrepriseId;
            await api(`/api/stages?etudiantId=${actorId()}&entrepriseId=${entrepriseId}`, {
                method: "POST", body: JSON.stringify(data)
            });
            form.reset();
            showFeedback("Proposition de stage envoyée.");
            await loadStudent();
        } else if (form.dataset.form === "declaration") {
            const data = formPayload(form);
            data.pourcentageAvancement = Number(data.pourcentageAvancement);
            await api(`/api/stages/${form.dataset.stageId}/declarations?etudiantId=${actorId()}`, {
                method: "POST", body: JSON.stringify(data)
            });
            showFeedback("Déclaration d’avancement enregistrée.");
            await renderStudentDetails(form.dataset.stageId);
        } else if (form.dataset.form === "deliverable") {
            const data = formPayload(form);
            data.etapeId = data.etapeId ? Number(data.etapeId) : null;
            await api(`/api/stages/${form.dataset.stageId}/livrables?etudiantId=${actorId()}`, {
                method: "POST", body: JSON.stringify(data)
            });
            showFeedback("Livrable déposé.");
            await renderStudentDetails(form.dataset.stageId);
        } else if (form.dataset.form === "step-decision") {
            return;
        } else if (form.dataset.form === "observation") {
            await api(`/api/stages/${form.dataset.stageId}/observations?enseignantId=${actorId()}`, {
                method: "POST", body: JSON.stringify(formPayload(form))
            });
            showFeedback("Retour publié.");
            await renderTeacherDetails(form.dataset.stageId);
        } else if (form.dataset.form === "meeting") {
            await api(`/api/stages/${form.dataset.stageId}/reunions?enseignantId=${actorId()}`, {
                method: "POST", body: JSON.stringify(formPayload(form))
            });
            showFeedback("Réunion planifiée.");
            await renderTeacherDetails(form.dataset.stageId);
            await loadTeacher();
        }
    } catch (error) {
        showFeedback(error.message, true);
    }
});

roleSelect.addEventListener("change", () => {
    sessionStorage.setItem("stage-role", roleSelect.value);
    loadView().catch(error => showFeedback(error.message, true));
});
actorInput.addEventListener("change", () => {
    sessionStorage.setItem("stage-actor-id", actorInput.value);
    loadView().catch(error => showFeedback(error.message, true));
});
$("#refresh").addEventListener("click", () => {
    loadView().catch(error => showFeedback(error.message, true));
});

loadView().catch(error => showFeedback(error.message, true));
