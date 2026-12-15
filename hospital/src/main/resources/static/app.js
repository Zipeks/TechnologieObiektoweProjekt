'use strict';

const SPECIALTIES = {
    ANESTHESIOLOGY: 'Anestezjologia',
    CARDIOLOGY: 'Kardiologia',
    DERMATOLOGY: 'Dermatologia',
    GERIATRICS: 'Geriatria',
    PUBLIC_HEALTH: 'Zdrowie publiczne',
    INTERNAL_MEDICINE: 'Choroby wewnętrzne',
    FAMILY_MEDICINE: 'Medycyna rodzinna',
    PEDIATRICS: 'Pediatria',
    NEUROLOGY: 'Neurologia',
    OPHTHALMOLOGY: 'Okulistyka',
    ORTHOPEDICS: 'Ortopedia',
};

const valueOf = field => (field !== null && typeof field === 'object' ? field.value : field);

const RESOURCES = [
    {
        id: 'patients',
        title: 'Pacjenci',
        addTitle: 'Dodaj pacjenta',
        endpoint: '/patients',
        emptyText: 'Brak pacjentów.',
        keyOf: patient => valueOf(patient.pesel),
        describe: patient => `${patient.name} ${patient.surname}`,
        fields: [
            {name: 'name', label: 'Imię'},
            {name: 'surname', label: 'Nazwisko'},
            {name: 'pesel', label: 'PESEL', placeholder: 'np. 44051401359'},
        ],
        columns: [
            {label: 'ID', value: patient => patient.id},
            {label: 'Imię', value: patient => patient.name},
            {label: 'Nazwisko', value: patient => patient.surname},
            {label: 'PESEL', value: patient => valueOf(patient.pesel)},
        ],
    },
    {
        id: 'doctors',
        title: 'Lekarze',
        addTitle: 'Dodaj lekarza',
        endpoint: '/doctors',
        emptyText: 'Brak lekarzy.',
        keyOf: doctor => valueOf(doctor.pwz),
        describe: doctor => `${doctor.name} ${doctor.surname}`,
        fields: [
            {name: 'name', label: 'Imię'},
            {name: 'surname', label: 'Nazwisko'},
            {name: 'pwz', label: 'Numer PWZ', placeholder: 'np. 3123456'},
            {name: 'medicalSpecialty', label: 'Specjalizacja', options: SPECIALTIES},
        ],
        columns: [
            {label: 'ID', value: doctor => doctor.id},
            {label: 'Imię', value: doctor => doctor.name},
            {label: 'Nazwisko', value: doctor => doctor.surname},
            {label: 'PWZ', value: doctor => valueOf(doctor.pwz)},
            {label: 'Specjalizacja', value: doctor => SPECIALTIES[doctor.medicalSpecialty] ?? doctor.medicalSpecialty},
        ],
    },
    {
        id: 'rooms',
        title: 'Gabinety',
        addTitle: 'Dodaj gabinet',
        endpoint: '/rooms',
        emptyText: 'Brak gabinetów.',
        keyOf: room => room.number,
        describe: room => `gabinet ${room.number}`,
        fields: [
            {name: 'number', label: 'Numer / oznaczenie', placeholder: 'np. 101'},
        ],
        columns: [
            {label: 'ID', value: room => room.id},
            {label: 'Numer', value: room => room.number},
        ],
    },
];


async function api(method, url, body) {
    const options = {method, headers: {}};
    if (body !== undefined) {
        options.headers['Content-Type'] = 'application/json';
        options.body = JSON.stringify(body);
    }

    let response;
    try {
        response = await fetch(url, options);
    } catch {
        throw new Error('Brak połączenia z serwerem. Czy aplikacja jest uruchomiona?');
    }

    if (!response.ok) {
        throw new Error(await errorMessageOf(response));
    }
    return response.status === 204 ? null : response.json();
}

async function errorMessageOf(response) {
    try {
        const problem = await response.json();
        return problem.detail ?? problem.title ?? `Błąd ${response.status}`;
    } catch {
        return `Błąd ${response.status}`;
    }
}

function el(tag, attributes = {}, ...children) {
    const element = document.createElement(tag);
    for (const [name, value] of Object.entries(attributes)) {
        if (name.startsWith('on')) {
            element.addEventListener(name.slice(2), value);
        } else {
            element.setAttribute(name, value);
        }
    }
    element.append(...children);
    return element;
}

const text = value => (value === null || value === undefined ? '—' : String(value));

class ResourceView {

    constructor(resource) {
        this.resource = resource;
        this.form = this.createForm();
        this.message = el('p', {class: 'message', role: 'status'});
        this.details = el('section', {class: 'card'});
        this.details.hidden = true;
        this.tableBody = el('tbody');

        this.root = el('section', {class: 'view', id: `view-${resource.id}`},
            el('div', {class: 'card'},
                el('h2', {}, resource.addTitle),
                this.form),
            this.message,
            this.details,
            el('div', {class: 'card'},
                el('div', {class: 'card-header'},
                    el('h2', {}, resource.title),
                    el('button', {type: 'button', class: 'secondary', onclick: () => this.refresh()}, 'Odśwież')),
                el('table', {},
                    el('thead', {},
                        el('tr', {},
                            ...resource.columns.map(column => el('th', {}, column.label)),
                            el('th', {class: 'actions-header'}, 'Akcje'))),
                    this.tableBody)));
        this.root.hidden = true;
    }

    createForm() {
        const labels = this.resource.fields.map(field => {
            const id = `${this.resource.id}-${field.name}`;
            const input = field.options
                ? el('select', {id, name: field.name},
                    el('option', {value: ''}, '— wybierz —'),
                    ...Object.entries(field.options).map(([value, label]) => el('option', {value}, label)))
                : el('input', {id, name: field.name, type: 'text', placeholder: field.placeholder ?? ''});
            return el('label', {for: id}, field.label, input);
        });

        return el('form', {class: 'form', onsubmit: event => this.create(event)},
            ...labels,
            el('button', {type: 'submit'}, 'Dodaj'));
    }

    async create(event) {
        event.preventDefault();
        const formData = new FormData(this.form);
        const body = {};
        for (const field of this.resource.fields) {
            const value = formData.get(field.name);
            // pusta lista rozwijana = brak wartości, backend zwróci czytelny komunikat
            body[field.name] = field.options && value === '' ? null : value;
        }

        try {
            const created = await api('POST', this.resource.endpoint, body);
            this.form.reset();
            this.showMessage(`Dodano: ${this.resource.describe(created)}.`, 'success');
        } catch (error) {
            this.showMessage(error.message, 'error');
        }
        await this.refresh();
    }

    async refresh() {
        try {
            const items = await api('GET', this.resource.endpoint);
            this.renderRows(items);
        } catch (error) {
            this.showMessage(`Nie udało się pobrać listy: ${error.message}`, 'error');
        }
    }

    renderRows(items) {
        if (items.length === 0) {
            const colspan = String(this.resource.columns.length + 1);
            this.tableBody.replaceChildren(
                el('tr', {}, el('td', {colspan, class: 'empty'}, this.resource.emptyText)));
            return;
        }

        this.tableBody.replaceChildren(...items.map(item =>
            el('tr', {},
                ...this.resource.columns.map(column => el('td', {}, text(column.value(item)))),
                el('td', {},
                    el('div', {class: 'actions'},
                        el('button', {type: 'button', class: 'secondary', onclick: () => this.showDetails(item)}, 'Szczegóły'),
                        el('button', {type: 'button', class: 'danger', onclick: () => this.remove(item)}, 'Usuń'))))));
    }

    async showDetails(item) {
        try {
            const entity = await api('GET', this.urlOf(item));
            this.details.replaceChildren(
                el('div', {class: 'card-header'},
                    el('h2', {}, `Szczegóły: ${this.resource.describe(entity)}`),
                    el('button', {type: 'button', class: 'secondary', onclick: () => this.hideDetails()}, 'Zamknij')),
                el('dl', {},
                    ...this.resource.columns.flatMap(column => [
                        el('dt', {}, column.label),
                        el('dd', {}, text(column.value(entity))),
                    ])));
            this.details.hidden = false;
        } catch (error) {
            this.showMessage(error.message, 'error');
            await this.refresh();
        }
    }

    hideDetails() {
        this.details.hidden = true;
    }

    async remove(item) {
        if (!confirm(`Czy na pewno usunąć: ${this.resource.describe(item)}?`)) {
            return;
        }
        try {
            await api('DELETE', this.urlOf(item));
            this.hideDetails();
            this.showMessage(`Usunięto: ${this.resource.describe(item)}.`, 'success');
        } catch (error) {
            this.showMessage(error.message, 'error');
        }
        await this.refresh();
    }

    urlOf(item) {
        return `${this.resource.endpoint}/${encodeURIComponent(this.resource.keyOf(item))}`;
    }

    showMessage(message, type) {
        this.message.textContent = message;
        this.message.className = `message ${type}`;
    }
}

function init() {
    const views = RESOURCES.map(resource => new ResourceView(resource));
    const tabButtons = views.map(view =>
        el('button', {type: 'button', class: 'tab', onclick: () => show(view)}, view.resource.title));

    document.getElementById('app').append(...views.map(view => view.root));
    document.getElementById('tabs').append(...tabButtons);

    function show(selected) {
        views.forEach((view, index) => {
            const active = view === selected;
            view.root.hidden = !active;
            tabButtons[index].classList.toggle('active', active);
        });
        selected.refresh();
    }

    show(views[0]);
}

document.addEventListener('DOMContentLoaded', init);
