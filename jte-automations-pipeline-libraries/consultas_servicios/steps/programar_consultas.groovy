// Registra el cron: cada intervaloHoras desde horaInicio hasta horaFin (HH:mm, mismo minuto) en config.zonaHoraria, todos los días.
// Ej. 09:30 → 18:30 cada 1 hora = 09:30, 10:30, ..., 18:30. Cada ejecución corre todas las consultas de la config.
void call() {
    def inicio    = String.valueOf(config.horaInicio).trim()
    def fin       = String.valueOf(config.horaFin).trim()
    def intervalo = config.intervaloHoras as Integer

    // HH:mm válido (0-23 : 0-59)
    def partes = { String nombre, String hora ->
        def p = hora.split(':')
        if (!(hora ==~ /\d{1,2}:\d{2}/) || p[0].toInteger() > 23 || p[1].toInteger() > 59) {
            error "${nombre} no válida en la configuración: '${hora}'. Formato esperado HH:mm (ej. 09:30)"
        }
        return [p[0].toInteger(), p[1].toInteger()]
    }

    def ini = partes('horaInicio', inicio)
    def fn  = partes('horaFin', fin)

    if (ini[1] != fn[1]) {
        error "horaInicio (${inicio}) y horaFin (${fin}) deben tener el mismo minuto: el cron repite el minuto cada hora"
    }
    if (ini[0] > fn[0]) {
        error "horaInicio (${inicio}) debe ser anterior o igual a horaFin (${fin})"
    }
    if (intervalo < 1 || intervalo > 23) {
        error "intervaloHoras no válido: ${config.intervaloHoras} (de 1 a 23)"
    }

    // Horas del rango: H1-H2 (cada hora) o H1-H2/N (cada N horas desde H1)
    def horasCron = (ini[0] == fn[0]) ? "${ini[0]}" : "${ini[0]}-${fn[0]}" + (intervalo > 1 ? "/${intervalo}" : '')
    def expresion = "TZ=${config.zonaHoraria}\n${ini[1]} ${horasCron} * * *"

    properties([
        pipelineTriggers([cron(expresion)])
    ])

    // Lista legible de las horas programadas
    def dos   = { int n -> n < 10 ? "0${n}" : "${n}" }
    def horas = []
    for (int h = ini[0]; h <= fn[0]; h += intervalo) {
        horas << "${dos(h)}:${dos(ini[1])}"
    }
    echo "Ejecuciones programadas todos los días (${config.zonaHoraria}): ${horas.join(', ')}"
}
