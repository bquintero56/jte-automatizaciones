fields {
    required {
        zonaHoraria     = String
        horaInicio      = String    // primera ejecución del día (HH:mm)
        horaFin         = String    // última ejecución del día (HH:mm, mismo minuto que horaInicio)
        intervaloHoras  = Integer   // cada cuántas horas entre horaInicio y horaFin
        timeoutSegundos = Integer
        codigosOk       = List
        estadoSiFalla   = String
        consultas       = List      // cada una: nombre, url, metodo; opcional: headers, body, auth (basic | bearer), token o credencial, codigosOk, proxy
    }
    optional {
        credencialTokens = String   // ID del Secret file con los tokens (líneas NOMBRE=token); cada consulta usa token: 'NOMBRE'
        proxy           = String    // ej. 'http://proxy.empresa.cl:8080'; vacío o ausente = sin proxy
        credencialProxy = String    // ID de credencial Username with password si el proxy pide usuario y clave
    }
}
