/**
 * AnimeBook - Catálogo unificado con formulario inline
 */

const ITEM_ENDPOINTS = {
    Libro: '/api/libros',
    Manga: '/api/mangas',
    Comic: '/api/comics'
};

const ITEM_TYPES = Object.keys(ITEM_ENDPOINTS);

let items = [];
let filters = {
    searchTerm: '',
    selectedType: 'Todos',
    yearFrom: '',
    yearTo: ''
};

let statusMessageTimer = null;
let formMode = 'create';
let editingItemId = null;

function normalizarTexto(valor) {
    return (valor ?? '').toString().toLowerCase();
}

function safeText(valor, fallback) {
    const texto = (valor ?? '').toString().trim();
    return texto === '' ? fallback : texto;
}

function getItemType(item, fallback = 'Manga') {
    return item?.type ?? item?.tipo ?? fallback;
}

function getItemId(item) {
    return item?.idLibro ?? item?.idManga ?? item?.idComic ?? item?.id ?? null;
}

function getItemTitle(item) {
    return safeText(item?.titulo, 'Sin título');
}

function getItemAuthorName(item) {
    return safeText(item?.nombreAutor ?? item?.autor?.nombre ?? item?.autorComic?.nombre, 'Sin Autor');
}

function getItemGenreName(item) {
    return safeText(item?.nombreGenero ?? item?.genero?.nombreGenero ?? item?.genero?.nombre, 'Sin género');
}

function getItemDate(item) {
    if (!item?.fechaPublicacion) {
        return null;
    }

    const date = new Date(item.fechaPublicacion);
    return Number.isNaN(date.getTime()) ? null : date;
}

function getItemYear(item) {
    const date = getItemDate(item);
    return date ? date.getFullYear() : null;
}

function normalizeFetchedItem(item, type) {
    return {
        ...item,
        type,
        id: getItemId(item),
        titulo: item?.titulo ?? '',
        sinopsis: item?.sinopsis ?? '',
        fechaPublicacion: item?.fechaPublicacion ?? null,
        nombreAutor: item?.nombreAutor ?? item?.autor?.nombre ?? 'Sin Autor',
        nombreGenero: item?.nombreGenero ?? item?.genero?.nombreGenero ?? item?.genero?.nombre ?? 'Sin género',
        volumen: item?.volumen ?? null,
        estado: item?.estado ?? '',
        franquicia: item?.franquicia ?? ''
    };
}

function showStatus(message, kind = 'info') {
    const status = document.getElementById('statusMessage');
    if (!status) {
        return;
    }

    if (statusMessageTimer) {
        window.clearTimeout(statusMessageTimer);
    }

    status.className = `status-message ${kind}`;
    status.textContent = message;
    status.classList.remove('hidden');

    statusMessageTimer = window.setTimeout(() => {
        status.classList.add('hidden');
    }, 3500);
}

function showFormMessage(message, kind = 'error') {
    const box = document.getElementById('formMessage');
    if (!box) {
        return;
    }

    box.className = `form-message ${kind}`;
    box.textContent = message;
    box.classList.remove('hidden');
}

function clearFormMessage() {
    const box = document.getElementById('formMessage');
    if (!box) {
        return;
    }

    box.textContent = '';
    box.className = 'form-message hidden';
}

function renderDynamicFields(type) {
    const container = document.getElementById('dynamicFields');
    if (!container) {
        return;
    }

    container.innerHTML = `
        <div class="form-row">
            <div class="input-group">
                <label for="itemGenre">Género</label>
                <input type="text" id="itemGenre" placeholder="Ej. Shonen, Fantasía, Acción" required>
            </div>
            ${type === 'Manga' ? `
                <div class="input-group">
                    <label for="itemVolume">Volumen</label>
                    <input type="number" id="itemVolume" min="1" placeholder="1">
                </div>
            ` : type === 'Comic' ? `
                <div class="input-group">
                    <label for="itemFranchise">Franquicia</label>
                    <input type="text" id="itemFranchise" placeholder="Ej. Marvel, DC">
                </div>
            ` : `
                <div class="input-group">
                    <label for="itemGenreHint">Tipo de libro</label>
                    <input type="text" id="itemGenreHint" value="Se usará el género del libro" disabled>
                </div>
            `}
        </div>
        ${type === 'Manga' ? `
            <div class="input-group">
                <label for="itemStatus">Estado</label>
                <input type="text" id="itemStatus" placeholder="En emisión">
            </div>
        ` : ''}
        <div class="form-hint">Se creará como un nuevo ${type.toLowerCase()} en el endpoint correspondiente.</div>
    `;
}

function fillFormFromItem(item) {
    const typeSelect = document.getElementById('itemType');
    const titleInput = document.getElementById('itemTitle');
    const authorInput = document.getElementById('itemAuthor');
    const dateInput = document.getElementById('itemDate');
    const synopsisInput = document.getElementById('itemSynopsis');
    const genreInput = document.getElementById('itemGenre');
    const volumeInput = document.getElementById('itemVolume');
    const statusInput = document.getElementById('itemStatus');
    const franchiseInput = document.getElementById('itemFranchise');

    const type = getItemType(item);
    typeSelect.value = type;
    titleInput.value = item?.titulo ?? '';
    authorInput.value = item?.nombreAutor ?? item?.autor?.nombre ?? '';
    dateInput.value = item?.fechaPublicacion ? String(item.fechaPublicacion).slice(0, 10) : '';
    synopsisInput.value = item?.sinopsis ?? '';
    genreInput.value = item?.nombreGenero ?? item?.genero?.nombreGenero ?? item?.genero?.nombre ?? '';

    if (volumeInput) volumeInput.value = item?.volumen ?? '';
    if (statusInput) statusInput.value = item?.estado ?? '';
    if (franchiseInput) franchiseInput.value = item?.franquicia ?? '';
}

function openItemPanel(mode = 'create', item = null) {
    const panel = document.getElementById('itemPanel');
    const title = document.getElementById('itemFormTitle');
    const typeSelect = document.getElementById('itemType');
    const saveButton = document.getElementById('saveItemButton');

    formMode = mode;
    editingItemId = item ? getItemId(item) : null;

    if (mode === 'create') {
        const selectedType = document.getElementById('selectedType')?.value;
        const type = ITEM_TYPES.includes(selectedType) ? selectedType : 'Manga';
        typeSelect.disabled = false;
        typeSelect.value = type;
        title.textContent = 'Nuevo Item';
        saveButton.textContent = 'Guardar item';
        renderDynamicFields(type);
    } else {
        const type = getItemType(item);
        typeSelect.disabled = true;
        title.textContent = 'Editar Item';
        saveButton.textContent = 'Actualizar item';
        fillFormFromItem(item);
        renderDynamicFields(type);
    }

    clearFormMessage();
    panel.classList.remove('hidden');
    panel.setAttribute('aria-hidden', 'false');
    panel.scrollIntoView({ behavior: 'smooth', block: 'start' });
}

function closeItemPanel() {
    const panel = document.getElementById('itemPanel');
    const form = document.getElementById('itemForm');
    const typeSelect = document.getElementById('itemType');

    formMode = 'create';
    editingItemId = null;
    form.reset();
    typeSelect.disabled = false;
    typeSelect.value = 'Manga';
    renderDynamicFields('Manga');
    clearFormMessage();
    panel.classList.add('hidden');
    panel.setAttribute('aria-hidden', 'true');
}

function buildPayloadFromForm(type) {
    const titulo = document.getElementById('itemTitle').value.trim();
    const autor = document.getElementById('itemAuthor').value.trim();
    const fechaPublicacion = document.getElementById('itemDate').value;
    const sinopsis = document.getElementById('itemSynopsis').value.trim();
    const genero = document.getElementById('itemGenre').value.trim();

    if (!titulo || !autor || !fechaPublicacion || !genero) {
        throw new Error('Título, autor, fecha de publicación y género son obligatorios.');
    }

    const payload = {
        titulo,
        sinopsis,
        fechaPublicacion,
        autor: { nombre: autor },
        genero: { nombreGenero: genero }
    };

    if (type === 'Manga') {
        const volume = document.getElementById('itemVolume').value;
        const status = document.getElementById('itemStatus').value.trim();
        if (!volume || Number(volume) < 1) {
            throw new Error('El volumen es obligatorio para el manga.');
        }
        if (!status) {
            throw new Error('El estado es obligatorio para el manga.');
        }
        payload.volumen = Number(volume);
        payload.estado = status;
    }

    if (type === 'Comic') {
        const franchise = document.getElementById('itemFranchise').value.trim();
        if (!franchise) {
            throw new Error('La franquicia es obligatoria para el comic.');
        }
        payload.franquicia = franchise;
    }

    return payload;
}

async function submitItemForm(event) {
    event.preventDefault();

    try {
        const type = document.getElementById('itemType').value;
        const payload = buildPayloadFromForm(type);
        const endpoint = ITEM_ENDPOINTS[type];
        const method = formMode === 'edit' ? 'PUT' : 'POST';

        if (formMode === 'edit' && editingItemId == null) {
            throw new Error('No se encontró el ID del elemento a editar.');
        }

        const url = formMode === 'edit' ? `${endpoint}/${editingItemId}` : endpoint;
        const response = await fetch(url, {
            method,
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });

        if (!response.ok) {
            const detail = await response.text();
            throw new Error(detail || 'No se pudo guardar el item.');
        }

        showFormMessage(formMode === 'edit' ? 'Item actualizado correctamente.' : 'Item creado correctamente.', 'success');
        showStatus(formMode === 'edit' ? 'Item actualizado correctamente.' : 'Item creado correctamente.', 'success');
        await loadAllItems();
        window.setTimeout(closeItemPanel, 500);
    } catch (error) {
        showFormMessage(error.message || 'No se pudo guardar el item.', 'error');
    }
}

async function deleteItem(item) {
    const type = getItemType(item);
    const id = getItemId(item);

    if (id == null) {
        showStatus('No se encontró el ID del registro para eliminar.', 'error');
        return;
    }

    const confirmed = window.confirm(`¿Eliminar "${getItemTitle(item)}"?`);
    if (!confirmed) {
        return;
    }

    try {
        const response = await fetch(`${ITEM_ENDPOINTS[type]}/${id}`, { method: 'DELETE' });
        if (!response.ok) {
            throw new Error('No se pudo eliminar el item.');
        }

        showStatus('Item eliminado correctamente.', 'success');
        await loadAllItems();
    } catch (error) {
        showStatus(error.message || 'No se pudo eliminar el item.', 'error');
    }
}

async function loadAllItems() {
    try {
        const results = await Promise.allSettled(ITEM_TYPES.map(async type => {
            const response = await fetch(ITEM_ENDPOINTS[type]);
            if (!response.ok) {
                throw new Error(`Error cargando ${type}`);
            }
            const data = await response.json();
            return data.map(item => normalizeFetchedItem(item, type));
        }));

        items = results.flatMap(result => result.status === 'fulfilled' ? result.value : []);
        applyFilters();
    } catch (error) {
        console.error('Error al conectar con la API:', error);
        renderConnectionError();
        showStatus('No se pudo actualizar el catálogo.', 'error');
    }
}

function renderConnectionError() {
    const grid = document.getElementById('gridItems');
    const count = document.getElementById('count');
    const emptyState = document.getElementById('emptyState');

    grid.innerHTML = '<p style="grid-column: 1/-1; text-align: center; color: #ff9999;">No se pudo conectar con el servidor. Asegúrate de que Spring Boot esté corriendo en el puerto 8080.</p>';
    count.innerText = '0';
    emptyState.classList.add('hidden');
}

function renderGrid(list) {
    const grid = document.getElementById('gridItems');
    const count = document.getElementById('count');
    const emptyState = document.getElementById('emptyState');

    grid.innerHTML = '';
    count.innerText = list.length;

    if (list.length === 0) {
        emptyState.classList.remove('hidden');
        return;
    }

    emptyState.classList.add('hidden');

    list.forEach((item, index) => {
        const card = document.createElement('div');
        card.className = 'card';

        const type = getItemType(item);
        const id = getItemId(item);
        const year = getItemYear(item);
        const coverColor = (id ?? index) % 2 === 0 ? '#8B4789' : '#7A3B6F';

        card.innerHTML = `
            <div class="cover-placeholder" style="background-color: ${coverColor}">📖</div>
            <div class="tags">
                <span class="badge badge-type">${type}</span>
                <span class="badge-year">${year ?? 'N/A'}</span>
                ${item?.volumen != null ? `<span class="badge" style="background: rgba(139, 71, 137, 0.5)">Vol. ${item.volumen}</span>` : ''}
                ${item?.franquicia ? `<span class="badge" style="background: rgba(245, 158, 11, 0.35)">${item.franquicia}</span>` : ''}
            </div>
            <h3 class="card-title">${getItemTitle(item)}</h3>
            <p class="card-author">${getItemAuthorName(item)}</p>
            <div style="margin-top: 10px; display: flex; justify-content: space-between; align-items: center; gap: 8px;">
                <span style="font-size: 0.7rem; color: #fcd34d; opacity: 0.8;">${getItemGenreName(item)}</span>
                <span style="font-size: 0.7rem; color: #fff; background: rgba(255,255,255,0.1); padding: 2px 6px; border-radius: 4px;">${item?.estado ?? 'Sin estado'}</span>
            </div>
            <div class="card-actions">
                <button type="button" class="btn-secondary" data-action="edit" data-type="${type}" data-id="${id ?? ''}" ${id == null ? 'disabled' : ''}>Editar</button>
                <button type="button" class="btn-danger" data-action="delete" data-type="${type}" data-id="${id ?? ''}" ${id == null ? 'disabled' : ''}>Eliminar</button>
            </div>
        `;

        grid.appendChild(card);
    });
}

function applyFilters() {
    const filtered = items.filter(item => {
        const typeMatches = filters.selectedType === 'Todos' || getItemType(item) === filters.selectedType;
        const textMatches = normalizarTexto(getItemTitle(item)).includes(filters.searchTerm)
            || normalizarTexto(getItemAuthorName(item)).includes(filters.searchTerm);

        const year = getItemYear(item);
        const fromMatches = !filters.yearFrom || (year != null && year >= Number(filters.yearFrom));
        const toMatches = !filters.yearTo || (year != null && year <= Number(filters.yearTo));

        return typeMatches && textMatches && fromMatches && toMatches;
    });

    renderGrid(filtered);
}

function setupEventListeners() {
    document.getElementById('searchTerm').addEventListener('input', event => {
        filters.searchTerm = normalizarTexto(event.target.value);
        applyFilters();
    });

    document.getElementById('selectedType').addEventListener('change', event => {
        filters.selectedType = event.target.value;
        applyFilters();
    });

    document.getElementById('toggleFilters').addEventListener('click', () => {
        document.getElementById('advancedFilters').classList.toggle('hidden');
    });

    document.getElementById('refreshItems').addEventListener('click', loadAllItems);
    document.getElementById('createItem').addEventListener('click', () => openItemPanel('create'));
    document.getElementById('closeItemModal').addEventListener('click', closeItemPanel);
    document.getElementById('cancelItemModal').addEventListener('click', closeItemPanel);
    document.getElementById('itemType').addEventListener('change', event => {
        renderDynamicFields(event.target.value);
    });
    document.getElementById('itemForm').addEventListener('submit', submitItemForm);

    document.getElementById('gridItems').addEventListener('click', event => {
        const button = event.target.closest('button[data-action]');
        if (!button) {
            return;
        }

        const itemId = button.dataset.id;
        const item = items.find(entry => String(getItemId(entry)) === String(itemId) && getItemType(entry) === button.dataset.type);

        if (!item) {
            showStatus('No se encontró el registro seleccionado.', 'error');
            return;
        }

        if (button.dataset.action === 'edit') {
            openItemPanel('edit', item);
        }

        if (button.dataset.action === 'delete') {
            deleteItem(item);
        }
    });

    document.getElementById('yearFrom').addEventListener('input', event => {
        filters.yearFrom = event.target.value;
        applyFilters();
    });

    document.getElementById('yearTo').addEventListener('input', event => {
        filters.yearTo = event.target.value;
        applyFilters();
    });
}

document.addEventListener('DOMContentLoaded', async () => {
    renderDynamicFields('Manga');
    setupEventListeners();
    await loadAllItems();
});