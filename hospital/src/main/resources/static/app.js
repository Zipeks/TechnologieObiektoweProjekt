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

const formatDate = date => date.split('-').reverse().join('.');
const formatTime = time => time.slice(0, 5);
const describeDoctor = doctor => `${doctor.name} ${doctor.surname} (PWZ ${valueOf(doctor.pwz)})`;
const termOf = duty => `${formatDate(duty.date)}, ${formatTime(duty.startTime)}–${formatTime(duty.endTime)}`;

const DUTY_COLUMNS = {
    id: {label: 'ID', value: duty => duty.id},
    doctor: {label: 'Lekarz', value: duty => describeDoctor(duty.doctor)},
    room: {label: 'Gabinet', value: duty => duty.room.number},
    date: {label: 'Dzień', value: duty => formatDate(duty.date)},
    start: {label: 'Od', value: duty => formatTime(duty.startTime)},
    end: {label: 'Do', value: duty => formatTime(duty.endTime)},
};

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
        related: {
            title: 'Dyżury lekarza',
            path: 'duties',
            emptyText: 'Lekarz nie ma przypisanych dyżurów.',
            columns: [DUTY_COLUMNS.room, DUTY_COLUMNS.date, DUTY_COLUMNS.start, DUTY_COLUMNS.end],
        },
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
        related: {
            title: 'Dyżury w gabinecie',
            path: 'duties',
            emptyText: 'Gabinet nie ma przypisanych dyżurów.',
            columns: [DUTY_COLUMNS.doctor, DUTY_COLUMNS.date, DUTY_COLUMNS.start, DUTY_COLUMNS.end],
        },
    },
    {
        id: 'duties',
        title: 'Dyżury',
        addTitle: 'Dodaj dyżur',
        endpoint: '/duties',
        emptyText: 'Brak dyżurów.',
        keyOf: duty => duty.id,
        describe: duty => `dyżur ${duty.doctor.name} ${duty.doctor.surname} w gabinecie ${duty.room.number} (${termOf(duty)})`,
        fields: [
            {name: 'doctorPwz', label: 'Lekarz', source: {endpoint: '/doctors', value: doctor => valueOf(doctor.pwz), label: describeDoctor}},
            {name: 'roomNumber', label: 'Gabinet', source: {endpoint: '/rooms', value: room => room.number, label: room => room.number}},
            {name: 'date', label: 'Dzień', type: 'date'},
            {name: 'startTime', label: 'Od', type: 'time'},
            {name: 'endTime', label: 'Do', type: 'time'},
        ],
        columns: Object.values(DUTY_COLUMNS),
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

const placeholderOption = () => el('option', {value: ''}, '— wybierz —');

function simpleTable(columns, items, emptyText) {
    const rows = items.length === 0
        ? [el('tr', {}, el('td', {colspan: String(columns.length), class: 'empty'}, emptyText))]
        : items.map(item => el('tr', {}, ...columns.map(column => el('td', {}, text(column.value(item))))));
    return el('table', {},
        el('thead', {}, el('tr', {}, ...columns.map(column => el('th', {}, column.label)))),
        el('tbody', {}, ...rows));
}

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
            const input = field.options || field.source
                ? el('select', {id, name: field.name},
                    placeholderOption(),
                    ...Object.entries(field.options ?? {}).map(([value, label]) => el('option', {value}, label)))
                : el('input', {id, name: field.name, type: field.type ?? 'text', placeholder: field.placeholder ?? ''});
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
            // pusta lista rozwijana, data lub godzina = brak wartości, backend zwróci czytelny komunikat
            const isPlainText = !field.options && !field.source && !field.type;
            body[field.name] = !isPlainText && value === '' ? null : value;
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
            await this.loadOptions();
            const items = await api('GET', this.resource.endpoint);
            this.renderRows(items);
        } catch (error) {
            this.showMessage(`Nie udało się pobrać listy: ${error.message}`, 'error');
        }
    }

    // listy wyboru zasilane z API (np. lekarze i gabinety w formularzu dyżuru)
    async loadOptions() {
        for (const field of this.resource.fields.filter(field => field.source)) {
            const select = this.form.elements[field.name];
            const selected = select.value;
            const items = await api('GET', field.source.endpoint);
            select.replaceChildren(placeholderOption(),
                ...items.map(item => el('option', {value: field.source.value(item)}, field.source.label(item))));
            if ([...select.options].some(option => option.value === selected)) {
                select.value = selected;
            }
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
            const sections = [
                el('div', {class: 'card-header'},
                    el('h2', {}, `Szczegóły: ${this.resource.describe(entity)}`),
                    el('button', {type: 'button', class: 'secondary', onclick: () => this.hideDetails()}, 'Zamknij')),
                el('dl', {},
                    ...this.resource.columns.flatMap(column => [
                        el('dt', {}, column.label),
                        el('dd', {}, text(column.value(entity))),
                    ])),
            ];
            if (this.resource.related) {
                sections.push(await this.relatedSection(entity));
            }
            this.details.replaceChildren(...sections);
            this.details.hidden = false;
        } catch (error) {
            this.showMessage(error.message, 'error');
            await this.refresh();
        }
    }

    // np. dyżury w szczegółach lekarza lub gabinetu
    async relatedSection(entity) {
        const {title, path, emptyText, columns} = this.resource.related;
        const items = await api('GET', `${this.urlOf(entity)}/${path}`);
        return el('div', {class: 'related'},
            el('h3', {}, title),
            simpleTable(columns, items, emptyText));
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
