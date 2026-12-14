package com.tfg.cursos.recomender;

import java.text.Normalizer;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class DiccionarioIntereses {

    // Tipos de coincidencia y sus puntuaciones iniciales
    public static final double COINCIDENCIA_DIRECTA = 1.00;
    public static final double CONCEPTO_RELACIONADO = 0.70;
    public static final double TERMINO_ESPECIFICO = 0.40;

    // Diccionario principal: interés -> términos -> puntuación
    private static final Map<String, Map<String, Double>> DICCIONARIO =
            new LinkedHashMap<>();

    static {
        inicializarDiccionario();
    }

    private DiccionarioIntereses() {
        // Evita crear instancias de esta clase
    }

    private static void inicializarDiccionario() {

        // 1. Programación
        agregar("Programación",
                1.00, 0.70, 0.40,
                Set.of("programming", "coding", "computer programming"),
                Set.of("algorithms", "software engineering",
                        "programming languages"),
                Set.of("python", "java", "c++", "c#", "javascript"));

        // 2. Desarrollo web
        agregar("Desarrollo web",
                1.00, 0.70, 0.40,
                Set.of("web development", "frontend", "front end",
                        "backend", "back end", "full stack"),
                Set.of("web applications", "web design"),
                Set.of("html", "css", "javascript", "react", "angular"));

        // 3. Inteligencia artificial
        agregar("Inteligencia artificial",
                1.00, 0.70, 0.40,
                Set.of("artificial intelligence", "ai", "ia"),
                Set.of("machine learning", "deep learning",
                        "neural networks", "natural language processing",
                        "nlp", "computer vision", "generative ai"),
                Set.of("tensorflow", "pytorch", "transformers"));

        // 4. Ciencia de datos
        agregar("Ciencia de datos",
                1.00, 0.70, 0.40,
                Set.of("data science", "ciencia de datos"),
                Set.of("data analysis", "data analytics", "big data",
                        "data mining", "data visualization"),
                Set.of("pandas", "numpy", "jupyter", "r programming"));

        // 5. Machine Learning
        agregar("Machine Learning",
                1.00, 0.70, 0.40,
                Set.of("machine learning", "ml", "aprendizaje automatico"),
                Set.of("supervised learning", "unsupervised learning",
                        "reinforcement learning", "predictive modeling",
                        "regression analysis"),
                Set.of("scikit learn", "xgboost", "gradient descent"));

        // 6. Ciberseguridad
        agregar("Ciberseguridad",
                1.00, 0.70, 0.40,
                Set.of("cybersecurity", "cyber security",
                        "information security", "ciberseguridad"),
                Set.of("ethical hacking", "network security",
                        "penetration testing", "malware"),
                Set.of("kali linux", "wireshark", "metasploit"));

        // 7. Bases de datos
        agregar("Bases de datos",
                1.00, 0.70, 0.40,
                Set.of("database", "databases", "bases de datos"),
                Set.of("database management", "data modeling",
                        "data warehousing", "relational database"),
                Set.of("sql", "mysql", "postgresql", "mongodb", "sqlite"));

        // 8. Diseño gráfico
        agregar("Diseño gráfico",
                1.00, 0.70, 0.40,
                Set.of("graphic design", "diseño grafico"),
                Set.of("typography", "illustration", "visual design"),
                Set.of("photoshop", "illustrator", "indesign"));

        // 9. Diseño UX/UI
        agregar("Diseño UX/UI",
                1.00, 0.70, 0.40,
                Set.of("ux design", "ui design", "user experience",
                        "user interface", "ux", "ui"),
                Set.of("usability", "wireframing", "prototyping",
                        "interaction design"),
                Set.of("figma", "sketch", "adobe xd"));

        // 10. Marketing digital
        agregar("Marketing digital",
                1.00, 0.70, 0.40,
                Set.of("digital marketing", "marketing online"),
                Set.of("seo", "sem", "social media marketing",
                        "content marketing", "email marketing"),
                Set.of("google analytics", "google ads", "meta ads"));

        // 11. Negocios y emprendimiento
        agregar("Negocios y emprendimiento",
                1.00, 0.70, 0.40,
                Set.of("business", "entrepreneurship", "startups"),
                Set.of("business strategy", "business development",
                        "innovation", "business management"),
                Set.of("business plan", "swot analysis"));

        // 12. Finanzas
        agregar("Finanzas",
                1.00, 0.70, 0.40,
                Set.of("finance", "financial management", "finanzas"),
                Set.of("investment", "accounting", "financial analysis",
                        "corporate finance"),
                Set.of("financial modeling", "discounted cash flow"));

        // 13. Gestión de proyectos
        agregar("Gestión de proyectos",
                1.00, 0.70, 0.40,
                Set.of("project management", "gestion de proyectos"),
                Set.of("agile", "scrum", "kanban", "project planning",
                        "risk management"),
                Set.of("jira", "trello", "asana"));

        // 14. Idiomas
        agregar("Idiomas",
                1.00, 0.70, 0.40,
                Set.of("languages", "language learning",
                        "language studies", "idiomas"),
                Set.of("translation", "linguistics", "english language",
                        "spanish language", "french language"),
                Set.of("toefl", "ielts", "dele"));

        // 15. Matemáticas
        agregar("Matemáticas",
                1.00, 0.70, 0.40,
                Set.of("mathematics", "math", "matematicas"),
                Set.of("algebra", "calculus", "linear algebra",
                        "discrete mathematics"),
                Set.of("mathematical modeling", "numerical methods"));

        // 16. Estadística
        agregar("Estadística",
                1.00, 0.70, 0.40,
                Set.of("statistics", "statistical analysis", "estadistica"),
                Set.of("probability", "regression analysis",
                        "hypothesis testing", "statistical modeling"),
                Set.of("r studio", "spss", "stata"));

        // 17. Cloud Computing
        agregar("Cloud Computing",
                1.00, 0.70, 0.40,
                Set.of("cloud computing", "cloud"),
                Set.of("cloud infrastructure", "cloud architecture",
                        "cloud services", "cloud native"),
                Set.of("aws", "amazon web services", "azure",
                        "google cloud", "gcp"));

        // 18. Desarrollo móvil
        agregar("Desarrollo móvil",
                1.00, 0.70, 0.40,
                Set.of("mobile development", "mobile app development",
                        "desarrollo movil"),
                Set.of("android development", "ios development",
                        "mobile applications"),
                Set.of("react native", "flutter", "swift", "kotlin"));

        // 19. Educación
        agregar("Educación",
                1.00, 0.70, 0.40,
                Set.of("education", "teaching", "educacion"),
                Set.of("pedagogy", "instructional design",
                        "e learning", "educational technology"),
                Set.of("moodle", "classroom management"));

        // 20. Productividad
        agregar("Productividad",
                1.00, 0.70, 0.40,
                Set.of("productivity", "personal productivity"),
                Set.of("time management", "organization",
                        "efficiency", "goal setting"),
                Set.of("notion", "todoist", "time tracking"));
    }

    private static void agregar(
            String interes,
            double pesoDirecto,
            double pesoRelacionado,
            double pesoEspecifico,
            Set<String> directos,
            Set<String> relacionados,
            Set<String> especificos) {

        Map<String, Double> terminos = new LinkedHashMap<>();

        directos.forEach(t ->
                terminos.put(normalizar(t), pesoDirecto));

        relacionados.forEach(t ->
                terminos.put(normalizar(t), pesoRelacionado));

        especificos.forEach(t ->
                terminos.put(normalizar(t), pesoEspecifico));

        DICCIONARIO.put(normalizar(interes),
                Collections.unmodifiableMap(terminos));
    }

    public static Map<String, Double> obtenerTerminos(String interes) {
        if (interes == null) {
            return Collections.emptyMap();
        }

        return DICCIONARIO.getOrDefault(
                normalizar(interes),
                Collections.emptyMap());
    }

    public static Map<String, Map<String, Double>> obtenerDiccionario() {
        return Collections.unmodifiableMap(DICCIONARIO);
    }

    public static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }

        String normalizado = Normalizer.normalize(
                texto.toLowerCase(Locale.ROOT),
                Normalizer.Form.NFD);

        return normalizado
                .replaceAll("\\p{M}", "")
                .replaceAll("[^a-z0-9+#]+", " ")
                .trim()
                .replaceAll("\\s+", " ");
    }
}