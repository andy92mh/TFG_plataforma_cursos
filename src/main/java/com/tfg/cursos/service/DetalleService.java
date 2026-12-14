package com.tfg.cursos.service;

import com.tfg.cursos.model.EstadoInscripcion;
import com.tfg.cursos.model.Rol;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Listados paginados que se abren al pulsar una tarjeta o una gráfica
 * de los paneles de administrador y profesor.
 */
@Service
@Transactional(readOnly = true)
public class DetalleService {

    public static final int TAMANO_PAGINA = 25;

    @PersistenceContext
    private EntityManager em;

    // ------------------------------------------------------------ resultado

    /** Una fila de la tabla: sus celdas y, si procede, el enlace de la primera. */
    public static class Fila {
        private final List<String> celdas;
        private final String enlace;

        public Fila(List<String> celdas, String enlace) {
            this.celdas = celdas;
            this.enlace = enlace;
        }

        public List<String> getCeldas() { return celdas; }
        public String getEnlace() { return enlace; }
    }

    /** Una página de resultados lista para pintar. */
    public static class Resultado {
        private final List<String> columnas;
        private final List<Fila> filas;
        private final long total;
        private final int pagina;
        private final int paginas;

        public Resultado(List<String> columnas, List<Fila> filas,
                         long total, int pagina, int paginas) {
            this.columnas = columnas;
            this.filas = filas;
            this.total = total;
            this.pagina = pagina;
            this.paginas = paginas;
        }

        public List<String> getColumnas() { return columnas; }
        public List<Fila> getFilas() { return filas; }
        public long getTotal() { return total; }
        public int getPagina() { return pagina; }
        public int getPaginas() { return paginas; }
    }

    // ------------------------------------------------------------- utilidades

    private static String txt(Object o) {
        return o == null ? "—" : String.valueOf(o);
    }

    private static String decimal(Object o) {
        if (o == null) return "—";
        return String.valueOf(Math.round(((Number) o).doubleValue() * 100) / 100.0);
    }

    public static String nombreEstado(Object estado) {
        if (estado == null) return "—";
        switch (String.valueOf(estado)) {
            case "INSCRITO": return "Inscrito";
            case "EN_CURSO": return "En curso";
            case "COMPLETADO": return "Completado";
            default: return String.valueOf(estado);
        }
    }

    public static String nombreRol(Object rol) {
        if (rol == null) return "—";
        switch (String.valueOf(rol)) {
            case "ADMIN": return "Administrador";
            case "PROFESOR": return "Profesor";
            case "ALUMNO": return "Alumno";
            default: return String.valueOf(rol);
        }
    }

    private static int numeroPaginas(long total) {
        return (int) Math.max(1, Math.ceil(total / (double) TAMANO_PAGINA));
    }

    private static int ajustarPagina(int pagina, int paginas) {
        return Math.min(Math.max(0, pagina), paginas - 1);
    }

    private static boolean hay(String s) {
        return s != null && !s.isBlank();
    }

    private static <T> TypedQuery<T> aplicar(TypedQuery<T> q, Map<String, Object> parametros) {
        for (Map.Entry<String, Object> p : parametros.entrySet()) {
            q.setParameter(p.getKey(), p.getValue());
        }
        return q;
    }

    // ----------------------------------------------------------------- cursos

    /**
     * Cursos del catálogo, opcionalmente de una categoría.
     * Se ordenan por inscritos, o por valoración si se pide.
     */
    public Resultado cursos(String categoria, boolean porValoracion, int pagina,
                            String enlaceBase) {

        Map<String, Object> parametros = new LinkedHashMap<>();
        String where = "";
        if (hay(categoria)) {
            where = " where c.categoria = :cat";
            parametros.put("cat", categoria);
        }

        String orden = porValoracion
                ? " order by c.valoracion desc, c.titulo"
                : " order by count(i) desc, c.titulo";

        long total = aplicar(em.createQuery(
                "select count(c) from Curso c" + where, Long.class), parametros)
                .getSingleResult();
        int paginas = numeroPaginas(total);
        int p = ajustarPagina(pagina, paginas);

        List<Object[]> filas = aplicar(em.createQuery(
                "select c.id, c.titulo, c.categoria, c.plataforma, c.valoracion, count(i) "
                        + "from Curso c left join Inscripcion i on i.curso = c" + where
                        + " group by c.id, c.titulo, c.categoria, c.plataforma, c.valoracion"
                        + orden, Object[].class), parametros)
                .setFirstResult(p * TAMANO_PAGINA)
                .setMaxResults(TAMANO_PAGINA)
                .getResultList();

        List<Fila> salida = new ArrayList<>();
        for (Object[] f : filas) {
            List<String> celdas = new ArrayList<>();
            celdas.add(txt(f[1]));
            celdas.add(txt(f[2]));
            celdas.add(txt(f[3]));
            celdas.add(decimal(f[4]));
            celdas.add(txt(f[5]));
            String enlace = enlaceBase == null ? null
                    : String.format(enlaceBase, ((Number) f[0]).longValue());
            salida.add(new Fila(celdas, enlace));
        }

        return new Resultado(
                List.of("Curso", "Categoría", "Plataforma", "Valoración", "Inscritos"),
                salida, total, p, paginas);
    }

    // --------------------------------------------------------------- usuarios

    /** Usuarios, opcionalmente de un rol. */
    public Resultado usuarios(Rol rol, int pagina) {

        Map<String, Object> parametros = new LinkedHashMap<>();
        String where = "";
        if (rol != null) {
            where = " where u.rol = :rol";
            parametros.put("rol", rol);
        }

        long total = aplicar(em.createQuery(
                "select count(u) from Usuario u" + where, Long.class), parametros)
                .getSingleResult();
        int paginas = numeroPaginas(total);
        int p = ajustarPagina(pagina, paginas);

        List<Object[]> filas = aplicar(em.createQuery(
                "select u.nombre, u.email, u.rol from Usuario u" + where
                        + " order by u.nombre", Object[].class), parametros)
                .setFirstResult(p * TAMANO_PAGINA)
                .setMaxResults(TAMANO_PAGINA)
                .getResultList();

        List<Fila> salida = new ArrayList<>();
        for (Object[] f : filas) {
            salida.add(new Fila(
                    List.of(txt(f[0]), txt(f[1]), nombreRol(f[2])), null));
        }

        return new Resultado(List.of("Nombre", "Correo", "Rol"),
                salida, total, p, paginas);
    }

    // ------------------------------------------------------- listados del alumno

    /**
     * Cursos en los que esta inscrito un alumno, con su profesor, su estado,
     * su progreso y la puntuacion que dio (si valoro el curso).
     */
    public Resultado misCursos(Long usuarioId, EstadoInscripcion estado, int pagina,
                               String enlaceBase) {

        Map<String, Object> parametros = new LinkedHashMap<>();
        parametros.put("uid", usuarioId);
        String where = " where i.usuario.id = :uid";
        if (estado != null) {
            where += " and i.estado = :estado";
            parametros.put("estado", estado);
        }

        long total = aplicar(em.createQuery(
                "select count(i) from Inscripcion i" + where, Long.class), parametros)
                .getSingleResult();
        int paginas = numeroPaginas(total);
        int p = ajustarPagina(pagina, paginas);

        List<Object[]> filas = aplicar(em.createQuery(
                "select c.id, c.titulo, pr.nombre, i.estado, i.progreso, v.puntuacion "
                        + "from Inscripcion i join i.curso c left join c.profesor pr "
                        + "left join Valoracion v on v.curso = c and v.usuario.id = :uid"
                        + where + " order by c.titulo", Object[].class), parametros)
                .setFirstResult(p * TAMANO_PAGINA)
                .setMaxResults(TAMANO_PAGINA)
                .getResultList();

        List<Fila> salida = new ArrayList<>();
        for (Object[] f : filas) {
            List<String> celdas = new ArrayList<>();
            celdas.add(txt(f[1]));
            celdas.add(f[2] == null ? "Sin profesor asignado" : txt(f[2]));
            celdas.add(nombreEstado(f[3]));
            celdas.add(f[4] == null ? "0 %" : f[4] + " %");
            celdas.add(f[5] == null ? "Sin valorar" : f[5] + " de 5");
            String enlace = enlaceBase == null ? null
                    : String.format(enlaceBase, ((Number) f[0]).longValue());
            salida.add(new Fila(celdas, enlace));
        }

        return new Resultado(
                List.of("Curso", "Profesor", "Estado", "Progreso", "Mi valoración"),
                salida, total, p, paginas);
    }

    /**
     * Valoraciones que ha dado un alumno, con el profesor del curso, su
     * comentario y la media actual del curso. Opcionalmente de una puntuacion.
     */
    public Resultado misValoraciones(Long usuarioId, Integer puntuacion, int pagina,
                                     String enlaceBase) {

        Map<String, Object> parametros = new LinkedHashMap<>();
        parametros.put("uid", usuarioId);
        String where = " where v.usuario.id = :uid";
        if (puntuacion != null) {
            where += " and v.puntuacion = :punto";
            parametros.put("punto", puntuacion);
        }

        long total = aplicar(em.createQuery(
                "select count(v) from Valoracion v" + where, Long.class), parametros)
                .getSingleResult();
        int paginas = numeroPaginas(total);
        int p = ajustarPagina(pagina, paginas);

        List<Object[]> filas = aplicar(em.createQuery(
                "select c.id, c.titulo, pr.nombre, v.puntuacion, v.comentario, c.valoracion "
                        + "from Valoracion v join v.curso c left join c.profesor pr"
                        + where + " order by v.fechaValoracion desc", Object[].class),
                parametros)
                .setFirstResult(p * TAMANO_PAGINA)
                .setMaxResults(TAMANO_PAGINA)
                .getResultList();

        List<Fila> salida = new ArrayList<>();
        for (Object[] f : filas) {
            List<String> celdas = new ArrayList<>();
            celdas.add(txt(f[1]));
            celdas.add(f[2] == null ? "Sin profesor asignado" : txt(f[2]));
            celdas.add(f[3] + " de 5");
            celdas.add(f[4] == null ? "—" : txt(f[4]));
            celdas.add(decimal(f[5]));
            String enlace = enlaceBase == null ? null
                    : String.format(enlaceBase, ((Number) f[0]).longValue());
            salida.add(new Fila(celdas, enlace));
        }

        return new Resultado(
                List.of("Curso", "Profesor", "Mi puntuación", "Mi comentario", "Media del curso"),
                salida, total, p, paginas);
    }

    // ----------------------------------------------------------- inscripciones

    /**
     * Inscripciones filtradas por estado, categoría, curso o profesor.
     * Cualquier filtro puede ser nulo.
     */
    public Resultado inscripciones(EstadoInscripcion estado, String categoria,
                                   Long cursoId, Long profesorId, int pagina,
                                   String enlaceBase) {

        Map<String, Object> parametros = new LinkedHashMap<>();
        List<String> condiciones = new ArrayList<>();
        if (estado != null) {
            condiciones.add("i.estado = :estado");
            parametros.put("estado", estado);
        }
        if (hay(categoria)) {
            condiciones.add("c.categoria = :cat");
            parametros.put("cat", categoria);
        }
        if (cursoId != null) {
            condiciones.add("c.id = :cid");
            parametros.put("cid", cursoId);
        }
        if (profesorId != null) {
            condiciones.add("c.profesor.id = :pid");
            parametros.put("pid", profesorId);
        }
        String where = condiciones.isEmpty() ? ""
                : " where " + String.join(" and ", condiciones);
        String desde = " from Inscripcion i join i.usuario u join i.curso c";

        long total = aplicar(em.createQuery(
                "select count(i)" + desde + where, Long.class), parametros)
                .getSingleResult();
        int paginas = numeroPaginas(total);
        int p = ajustarPagina(pagina, paginas);

        List<Object[]> filas = aplicar(em.createQuery(
                "select c.id, c.titulo, u.nombre, u.email, i.estado, i.progreso"
                        + desde + where + " order by c.titulo, u.nombre", Object[].class),
                parametros)
                .setFirstResult(p * TAMANO_PAGINA)
                .setMaxResults(TAMANO_PAGINA)
                .getResultList();

        List<Fila> salida = new ArrayList<>();
        for (Object[] f : filas) {
            List<String> celdas = new ArrayList<>();
            celdas.add(txt(f[1]));
            celdas.add(txt(f[2]));
            celdas.add(txt(f[3]));
            celdas.add(nombreEstado(f[4]));
            celdas.add(f[5] == null ? "0 %" : f[5] + " %");
            String enlace = enlaceBase == null ? null
                    : String.format(enlaceBase, ((Number) f[0]).longValue());
            salida.add(new Fila(celdas, enlace));
        }

        return new Resultado(
                List.of("Curso", "Alumno", "Correo", "Estado", "Progreso"),
                salida, total, p, paginas);
    }
}
