'use strict';
const $ = selector => document.querySelector(selector);
const dialog = $('dialog');
const escapeHtml = value => String(value).replaceAll('&','&amp;').replaceAll('<','&lt;')
    .replaceAll('>','&gt;').replaceAll('"','&quot;');
let session = {}, movies = [], purchases = [], genres = [], genre = '', timer;
const owned = id => purchases.find(p => p.movieId === id);
const management = () => session.admin && location.hash === '#admin';
const library = () => !session.admin && location.hash === '#library';

function toast(text) {
    clearTimeout(timer);
    $('#toast').textContent = text;
    $('#toast').hidden = false;
    timer = setTimeout(() => $('#toast').hidden = true, 3400);
}

async function api(path, method = 'GET', data) {
    const headers = {};
    if (method !== 'GET') headers['X-CSRF-TOKEN'] = session.token;
    let body = data;
    if (data && !(data instanceof URLSearchParams)) {
        headers['Content-Type'] = 'application/json';
        body = JSON.stringify(data);
    }
    const response = await fetch(path, {method, headers, body});
    const result = await response.json().catch(() => null);
    if (!response.ok) throw new Error(result?.message ||
        (response.status === 401 ? 'Проверьте логин и пароль' : 'Доступ закрыт. Обновите страницу и войдите снова'));
    return result;
}

window.addEventListener('unhandledrejection', event => {
    if (dialog.open) $('#error').textContent = event.reason.message;
    else toast(event.reason.message);
});

async function refresh() {
    session = await api('/api/session');
    [movies, genres, purchases] = await Promise.all([
        api('/api/movies'), api('/api/genres'),
        session.login && !session.admin ? api('/api/library') : []
    ]);
    $('#account').textContent = session.login ? session.login + ' · Выйти' : 'Войти';
    $('#personal').href = session.admin ? '#admin' : '#library';
    $('#personal').textContent = session.admin ? 'Управление' : 'Моя коллекция';
    render();
}

function render() {
    const admin = management(), mine = library(), home = !admin && !mine;
    $('#personal').classList.toggle('active', !home);
    $('nav a').classList.toggle('active', home);
    $('#heading').textContent = admin ? 'Управление фильмами' : mine ? 'Моя коллекция' : 'Все фильмы';
    $('#create').hidden = !admin;
    const hero = $('#hero'), featured = movies[0];
    hero.hidden = !home || !featured || !!genre || !!$('#query').value;
    if (!hero.hidden) {
        hero.style.backgroundImage = `linear-gradient(90deg,#110e1af5, #160e1f99 42%, transparent 90%),url(/art/${featured.clip}.jpg)`;
        hero.innerHTML = `<div class="eyebrow">Выбор редакции &nbsp; / &nbsp; ★ ${featured.rating}</div>
            <h1>${escapeHtml(featured.title)}</h1><p>${escapeHtml(featured.synopsis)}</p>
            <div class="actions"><button>${owned(featured.id) ? '▶ Смотреть' : 'О фильме →'}</button>
            <span>${featured.year} &nbsp; · &nbsp; 12 сек</span></div>`;
        hero.querySelector('button').onclick = () => owned(featured.id) ? play(featured) : details(featured);
    }
    $('#genres').replaceChildren(...['', ...genres].map(name => {
        const chip = document.createElement('button');
        chip.textContent = name || 'Все жанры';
        chip.className = genre === name ? 'active' : '';
        chip.onclick = () => { genre = name; render(); };
        return chip;
    }));
    const key = $('#order').value;
    const list = movies.filter(m => (!mine || owned(m.id)) && (!genre || m.genres.includes(genre))
        && m.title.toLowerCase().includes($('#query').value.trim().toLowerCase()));
    if (key) list.sort((a,b) => key === 'price' ? a.price-b.price : b[key]-a[key]);
    $('#grid').replaceChildren(...list.map(m => {
        const card = document.createElement('button');
        card.className = 'card';
        const purchase = owned(m.id);
        card.innerHTML = `<div class="poster"><img src="/art/${m.clip}.jpg" alt=""><span>★ ${m.rating}</span></div>
            <div class="row"><strong>${escapeHtml(m.title)}</strong><b>${purchase ? '▶ Смотреть' : m.price+' ₸'}</b></div>
            <small>${m.year} · ${m.genres.join(' / ')}${admin ? ' · Изменить' : ''}</small>
            ${mine ? '<br><small>Куплено '+new Date(purchase.boughtAt).toLocaleDateString('ru')+' за '+purchase.paid+' ₸</small>' : ''}`;
        card.onclick = () => admin ? editor(m) : mine ? play(m) : details(m);
        return card;
    }));
    if (!list.length) $('#grid').textContent = mine && !purchases.length ?
        (session.login ? 'Здесь появятся купленные фильмы.' : 'Войдите, чтобы открыть коллекцию.') : 'Фильмы не найдены.';
}

function modal(html) {
    $('#error').textContent = '';
    $('#content').innerHTML = html;
    if (!dialog.open) dialog.showModal();
}
$('.close').onclick = () => dialog.close();
dialog.onclose = () => { if (!dialog.open) $('#content').replaceChildren(); };

function login(after) {
    modal(`<h2>Вход в Кадр</h2><form>
        <label>Логин<input name="username" autocomplete="username" required autofocus></label>
        <label>Пароль<input type="password" name="password" autocomplete="current-password" required></label>
        <div class="actions"><button>Войти</button></div></form>
        <p class="hint">Демо для зрителя · viewer / movie-demo</p>`);
    $('dialog form').onsubmit = async e => {
        e.preventDefault();
        await api('/login','POST',new URLSearchParams(new FormData(e.target)));
        await refresh();
        dialog.close();
        if (session.admin) location.hash = 'admin';
        else if (after) after();
    };
}

$('#account').onclick = async () => {
    if (!session.login) return login();
    await api('/logout','POST');
    location.hash = 'catalog';
    await refresh();
};

function play(movie) {
    modal(`<h2>${escapeHtml(movie.title)}</h2>
        <video controls autoplay playsinline src="/api/library/${movie.id}/video"></video>`);
}

function details(m) {
    const bought = owned(m.id);
    modal(`<img src="/art/${m.clip}.jpg" alt=""><h2>${escapeHtml(m.title)}</h2>
        <p><b>★ ${m.rating}</b> · ${m.year} · ${m.genres.join(' / ')} · 12 сек</p>
        <p>${escapeHtml(m.synopsis)}</p>
        <button id="action">${session.admin ? 'Редактировать' : bought ? '▶ Смотреть' :
            session.login ? 'Купить за '+m.price+' ₸' : 'Войти для покупки · '+m.price+' ₸'}</button>
        ${!bought && !session.admin ? '<div class="hint">Учебная покупка без списания денег</div>' : ''}`);
    $('#action').onclick = async () => {
        if (session.admin) return editor(m);
        if (!session.login) return login(() => details(m));
        if (!bought) {
            await api('/api/library/'+m.id,'POST');
            await refresh();
        }
        play(m);
    };
}

function editor(m = {title:'', year:new Date().getFullYear(), price:300, rating:8, genres:[], synopsis:'', clip:1}) {
    modal(`<h2>${m.id ? 'Изменить фильм' : 'Новый фильм'}</h2><form>
        <label>Название<input name="title" maxlength="90" required value="${escapeHtml(m.title)}"></label>
        <div class="nums">
        <label>Год<input name="year" type="number" min="1888" max="${new Date().getFullYear()}" required value="${m.year}"></label>
        <label>Рейтинг<input name="rating" type="number" min="0" max="10" step="0.1" required value="${m.rating}"></label>
        <label>Цена, ₸<input name="price" type="number" min="1" max="50000" required value="${m.price}"></label></div>
        <label>Описание<textarea name="synopsis" rows="3" maxlength="400" required>${escapeHtml(m.synopsis)}</textarea></label>
        <label>Ролик<select name="clip">${['Горы','Лес','Город','Луна','Север','Мегаполис'].map((name,i) =>
            `<option value="${i+1}" ${m.clip===i+1?'selected':''}>${i+1} · ${name}</option>`).join('')}</select></label>
        <fieldset><legend>Жанры</legend>${genres.map(g => `<label><input type="checkbox" name="genres"
            value="${g}" ${m.genres.includes(g)?'checked':''}> ${g}</label>`).join('')}</fieldset>
        <div class="actions"><button>Сохранить</button>
        ${m.id ? '<button type="button" class="soft danger" id="remove">Удалить</button>' : ''}</div></form>`);
    const path = '/api/admin/movies' + (m.id ? '/'+m.id : '');
    $('dialog form').onsubmit = async e => {
        e.preventDefault();
        const form = new FormData(e.target);
        const data = Object.fromEntries(form);
        data.genres = form.getAll('genres');
        for (const key of ['year','rating','price','clip']) data[key] = Number(data[key]);
        await api(path, m.id ? 'PUT' : 'POST', data);
        dialog.close();
        resetFilters();
        await refresh();
        toast('Фильм сохранён');
    };
    if (m.id) $('#remove').onclick = async () => {
        if (!confirm('Удалить фильм «'+m.title+'»?')) return;
        await api(path,'DELETE');
        dialog.close();
        await refresh();
        toast('Фильм удалён');
    };
}

function resetFilters() {
    genre = $('#query').value = $('#order').value = '';
}
$('#create').onclick = () => editor();
$('#query').oninput = $('#order').onchange = render;
window.onhashchange = () => {
    resetFilters();
    render();
    if (library() && !session.login) login();
};
refresh();
