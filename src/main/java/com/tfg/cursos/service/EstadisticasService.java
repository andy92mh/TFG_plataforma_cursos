package com.tfg.cursos.service;

import com.tfg.cursos.model.EstadoInscripcion;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Estadisticas de los dashboards, calculadas con consultas agregadas (JPQL). */
@Service
@Transactional(readOnly = true)
public class EstadisticasService {

    @PersistenceContext
    private EntityManager em;

    private static long num(Object o) {
        return o == null ? 0 : ((Number) o).longValue();
    }

    private static double dec(Object o, int decimales) {
        if (o == null) return 0;
        double f = Math.pow(10, decimales);
        return Math.round(((Number) o).doubleValue() * f) / f;
    }

    /** Pares etiqueta/valor listos para serializar a JSON. */
    private static List<Map<String, Object>> pares(List<Object[]> filas) {
        List<Map<String, Object>> salida = new ArrayList<>();
        for (Object[] f : filas) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("etiqueta", String.valueOf(f[0]));
            m.put("valor", num(f[1]));
            salida.add(m);
        }
        return salida;
    }

    // ---------------------------------------------------------------- admin

    public Map<String, Object> admin() {
        Map<String, Object> r = new LinkedHashMap<>();

        r.put("totalCursos", num(em.createQuery(
                "select count(c) from Curso c").getSingleResult()));
        r.put("totalUsuarios", num(em.createQuery(
                "select count(u) from Usuario u").getSingleResult()));
        r.put("totalInscripciones", num(em.createQuery(
                "select count(i) from Inscripcion i").getSingleResult()));
        r.put("totalCompletadas", num(em.createQuery(
                "select count(i) from Inscripcion i where i.estado = :e")
                .setParameter("e", EstadoInscripcion.COMPLETADO).getSingleResult()));
        r.put("valoracionMedia", dec(em.createQuery(
                "select avg(c.valoracion) from Curso c").getSingleResult(), 2));

        @SuppressWarnings("unchecked")
        List<Object[]> porCategoria = em.createQuery(
                "select i.curso.categoria, count(i) from Inscripcion i "
                        + "group by i.curso.categoria order by count(i) desc")
                .setMaxResults(8).getResultList();
        r.put("inscripcionesPorCategoria", pares(porCategoria));

        @SuppressWarnings("unchecked")
        List<Object[]> porEstado = em.createQuery(
                "select i.estado, count(i) from Inscripcion i group by i.estado")
                .getResultList();
        r.put("inscripcionesPorEstado", pares(porEstado));

        @SuppressWarnings("unchecked")
        List<Object[]> porRol = em.createQuery(
                "select u.rol, count(u) from Usuario u group by u.rol")
                .getResultList();
        r.put("usuariosPorRol", pares(porRol));

        @SuppressWarnings("unchecked")
        List<Object[]> top = em.createQuery(
                "select i.curso.titulo, count(i), i.curso.id from Inscripcion i "
                        + "group by i.curso.id, i.curso.titulo order by count(i) desc")
                .setMaxResults(5).getResultList();
        List<Map<String, Object>> masInscritos = new ArrayList<>();
        for (Object[] f : top) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("etiqueta", String.valueOf(f[0]));
            m.put("valor", num(f[1]));
            m.put("id", num(f[2]));
            masInscritos.add(m);
        }
        r.put("cursosMasInscritos", masInscritos);

        return r;
    }

    // ------------------------------------------------------------- profesor

    /** Cursos por pagina en el listado del profesor. */
    public static final int TAMANO_PAGINA = 20;
    private static final int MAX_GRAFICO = 10;

    private static String normalizar(String t) {
        if (t == null) return "";
        return java.text.Normalizer.normalize(t, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase().trim();
    }

    public Map<String, Object> profesor(Long profesorId, String buscar) {
        return profesor(profesorId, buscar, 0);
    }

    /** Datos del panel del profesor; el listado de cursos va paginado. */
    public Map<String, Object> profesor(Long profesorId, String buscar, int pagina) {
        Map<String, Object> r = new LinkedHashMap<>();

        @SuppressWarnings("unchecked")
        List<Object[]> filas = em.createQuery(
                "select c.id, c.titulo, count(i), avg(i.progreso), "
                        + "sum(case when i.estado = :completado then 1 else 0 end), "
                        + "c.categoria, c.descripcion "
                        + "from Curso c left join Inscripcion i on i.curso = c "
                        + "where c.profesor.id = :pid "
                        + "group by c.id, c.titulo, c.categoria, c.descripcion "
                        + "order by c.titulo")
                .setParameter("completado", EstadoInscripcion.COMPLETADO)
                .setParameter("pid", profesorId)
                .getResultList();

        @SuppressWarnings("unchecked")
        List<Object[]> materiales = em.createQuery(
                "select m.curso.id, count(m) from Material m "
                        + "where m.curso.profesor.id = :pid group by m.curso.id")
                .setParameter("pid", profesorId).getResultList();
        Map<Long, Long> materialesPorCurso = new LinkedHashMap<>();
        for (Object[] f : materiales) {
            materialesPorCurso.put(num(f[0]), num(f[1]));
        }

        List<Map<String, Object>> cursos = new ArrayList<>();
        long inscritosTotal = 0;
        for (Object[] f : filas) {
            Map<String, Object> m = new LinkedHashMap<>();
            long id = num(f[0]);
            m.put("id", id);
            m.put("titulo", String.valueOf(f[1]));
            m.put("inscritos", num(f[2]));
            m.put("progresoMedio", dec(f[3], 1));
            m.put("completados", num(f[4]));
            m.put("categoria", f[5] == null ? "" : String.valueOf(f[5]));
            m.put("descripcion", f[6] == null ? "" : String.valueOf(f[6]));
            m.put("materiales", materialesPorCurso.getOrDefault(id, 0L));
            inscritosTotal += num(f[2]);
            cursos.add(m);
        }

        // Grafico: los cursos con mas inscritos, sin los que no tienen ninguno
        // (independiente de la busqueda).
        List<Map<String, Object>> top = new ArrayList<>(
                cursos.stream().filter(c -> (Long) c.get("inscritos") > 0).toList());
        top.sort((a, b) -> Long.compare((Long) b.get("inscritos"), (Long) a.get("inscritos")));
        r.put("topCursos", top.subList(0, Math.min(MAX_GRAFICO, top.size())));

        // Listado: filtrado por titulo/categoria y paginado.
        String q = normalizar(buscar);
        List<Map<String, Object>> coincidencias = q.isEmpty() ? cursos
                : cursos.stream().filter(c -> normalizar((String) c.get("titulo")).contains(q)
                        || normalizar((String) c.get("categoria")).contains(q)).toList();

        int paginas = Math.max(1, (int) Math.ceil(coincidencias.size() / (double) TAMANO_PAGINA));
        int p = Math.min(Math.max(0, pagina), paginas - 1);
        int desde = p * TAMANO_PAGINA;
        int hasta = Math.min(desde + TAMANO_PAGINA, coincidencias.size());

        r.put("cursos", coincidencias.subList(desde, hasta));
        r.put("coincidencias", coincidencias.size());
        r.put("pagina", p);
        r.put("paginas", paginas);
        r.put("desde", coincidencias.isEmpty() ? 0 : desde + 1);
        r.put("hasta", hasta);
        r.put("buscar", buscar == null ? "" : buscar);
        r.put("totalCursos", cursos.size());
        r.put("totalInscripciones", inscritosTotal);
        return r;
    }

    // --------------------------------------------------------------- alumno

    /**
     * Datos del panel del alumno: cuantos cursos tiene en cada estado, las
     * puntuaciones que ha dado y el progreso de los cursos que tiene en marcha.
     */
    public Map<String, Object> alumno(Long usuarioId) {
        Map<String, Object> r = new LinkedHashMap<>();

        @SuppressWarnings("unchecked")
        List<Object[]> estados = em.createQuery(
                "select i.estado, count(i) from Inscripcion i "
                        + "where i.usuario.id = :uid group by i.estado")
                .setParameter("uid", usuarioId).getResultList();

        long inscritos = 0;
        long enCurso = 0;
        long completados = 0;
        for (Object[] f : estados) {
            long n = num(f[1]);
            inscritos += n;
            if (f[0] == EstadoInscripcion.EN_CURSO) enCurso = n;
            if (f[0] == EstadoInscripcion.COMPLETADO) completados = n;
        }
        r.put("totalInscritos", inscritos);
        r.put("enCurso", enCurso);
        r.put("completados", completados);
        r.put("porEstado", pares(estados));

        // Puntuaciones dadas por el alumno: siempre las cinco, aunque sean cero.
        @SuppressWarnings("unchecked")
        List<Object[]> puntuaciones = em.createQuery(
                "select v.puntuacion, count(v) from Valoracion v "
                        + "where v.usuario.id = :uid group by v.puntuacion")
                .setParameter("uid", usuarioId).getResultList();
        Map<Long, Long> porPuntuacion = new LinkedHashMap<>();
        long valorados = 0;
        for (Object[] f : puntuaciones) {
            porPuntuacion.put(num(f[0]), num(f[1]));
            valorados += num(f[1]);
        }
        List<Map<String, Object>> misPuntuaciones = new ArrayList<>();
        for (long punto = 1; punto <= 5; punto++) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("etiqueta", String.valueOf(punto));
            m.put("valor", porPuntuacion.getOrDefault(punto, 0L));
            misPuntuaciones.add(m);
        }
        r.put("valorados", valorados);
        r.put("misPuntuaciones", misPuntuaciones);

        // Cursos en marcha, de mas a menos avanzados.
        @SuppressWarnings("unchecked")
        List<Object[]> enMarcha = em.createQuery(
                "select c.id, c.titulo, i.progreso from Inscripcion i join i.curso c "
                        + "where i.usuario.id = :uid and i.estado = :estado "
                        + "order by i.progreso desc, c.titulo")
                .setParameter("uid", usuarioId)
                .setParameter("estado", EstadoInscripcion.EN_CURSO)
                .setMaxResults(MAX_GRAFICO).getResultList();
        List<Map<String, Object>> progresoCursos = new ArrayList<>();
        for (Object[] f : enMarcha) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", num(f[0]));
            m.put("titulo", String.valueOf(f[1]));
            m.put("progreso", num(f[2]));
            progresoCursos.add(m);
        }
        r.put("progresoCursos", progresoCursos);
        return r;
    }
}
