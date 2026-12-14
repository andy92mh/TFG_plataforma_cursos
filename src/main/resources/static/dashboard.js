/* Funciones comunes de los dashboards (Chart.js).
   Si se indica "destino", al pulsar una barra o un sector se abre
   el listado correspondiente (destino recibe el dato y devuelve la URL). */
const Dashboard = (() => {
    const AZUL = '#2b4bd6';
    const PALETA = ['#2b4bd6', '#e0a800', '#2a9d8f', '#8e5ea2', '#c0392b'];

    const acortar = (t, n = 28) => (t.length > n ? t.slice(0, n - 1) + '…' : t);

    /** Añade a las opciones el clic y el cursor de mano. */
    function interactivo(opciones, datos, destino) {
        if (!destino) return opciones;
        opciones.onClick = (evento, elementos) => {
            if (!elementos.length) return;
            const url = destino(datos[elementos[0].index]);
            if (url) window.location.href = url;
        };
        opciones.onHover = (evento, elementos) => {
            if (evento.native && evento.native.target) {
                evento.native.target.style.cursor = elementos.length ? 'pointer' : 'default';
            }
        };
        return opciones;
    }

    function barras(id, datos, titulo, horizontal, destino) {
        new Chart(document.getElementById(id), {
            type: 'bar',
            data: {
                labels: datos.map(d => acortar(d.etiqueta)),
                datasets: [{ label: titulo, data: datos.map(d => d.valor), backgroundColor: AZUL }]
            },
            options: interactivo({
                indexAxis: horizontal ? 'y' : 'x',
                maintainAspectRatio: false,
                plugins: { legend: { display: false } },
                scales: { [horizontal ? 'x' : 'y']: { beginAtZero: true, ticks: { precision: 0 } } }
            }, datos, destino)
        });
    }

    function rosca(id, datos, nombrar, destino) {
        new Chart(document.getElementById(id), {
            type: 'doughnut',
            data: {
                labels: datos.map(d => (nombrar ? nombrar(d.etiqueta) : d.etiqueta)),
                datasets: [{ data: datos.map(d => d.valor), backgroundColor: PALETA }]
            },
            options: interactivo({
                maintainAspectRatio: false,
                plugins: { legend: { position: 'bottom' } }
            }, datos, destino)
        });
    }

    const nombreEstado = e => ({ INSCRITO: 'Inscrito', EN_CURSO: 'En curso', COMPLETADO: 'Completado' }[e] || e);
    const nombreRol = r => ({ ADMIN: 'Administradores', PROFESOR: 'Profesores', ALUMNO: 'Alumnos' }[r] || r);

    return { barras, rosca, interactivo, nombreEstado, nombreRol, AZUL, acortar };
})();
