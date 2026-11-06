url: https://github.com/feligonzalezr-ctrl/VitairosM

# VITAIROS-M – Experiencia móvil de orientación y acompañamiento (MVP académico)

Proyecto de **DSY1105 Desarrollo de Aplicaciones Móviles (DuocUC)**, basado en el caso VITAIROS-M (VITAIROS SpA, CITT Duoc UC Valparaíso).

**Integrantes:** _(completar)_ · **Equipo N°:** _(completar)_

> MVP con datos ficticios o sintéticos. VITAIROS-M no diagnostica, no entrega terapia ni reemplaza la atención profesional.

## Pantallas implementadas
1. **Onboarding y acceso demo:** límites éticos, aceptación explícita, registro, login y "Ingresar como Usuario Demo".
2. **Home de continuidad:** saludo, check-in de hoy, "Tu próximo paso", próxima cita, historial y acceso a ayuda urgente.
3. **Check-in emocional e historial:** 5 niveles de ánimo (solo el ánimo es obligatorio), categoría, etiquetas, energía y nota; bitácora cronológica con resumen de 7 días; editar y eliminar.
4. **Orientación conversacional:** chat con respuestas rápidas guiado por un árbol de decisiones fijo, que termina en "Tu próximo paso". Incluye respiración guiada animada.
5. **Profesionales y citas ficticias:** catálogo con filtro, horarios simulados, motivo, autorización de guía de contexto, estados de la cita (Solicitada, Confirmada, Reprogramada, Cancelada, Realizada) y vista profesional de prueba.

## Seguridad y ética
- Botón **Ayuda urgente** visible en las pantallas principales.
- **Protocolo de crisis:** si el chat o la nota del check-in contienen expresiones críticas, se interrumpe el flujo y se muestra una pantalla de alta prioridad con llamadas de un toque (*4141, Salud Responde, SAMU) y contacto de persona de confianza (mensaje automático simulado).
- Los números oficiales **deben verificarse antes de cualquier despliegue real**. La detección de expresiones críticas es una demo y no sustituye una validación clínica.
- Bloqueo local opcional con PIN de 4 dígitos. Gráficos y mensajes sin diagnóstico ni puntajes de salud mental.

## Arquitectura (MVVM)
- `data/`: entidades y DAOs de Room, `Repositorio` y `Mocks` (profesionales y árbol de diálogo ficticios, reemplazables).
- `viewmodel/`: `AuthViewModel`, `CheckInViewModel`, `ChatViewModel`, `CitasViewModel`.
- `ui/`: pantallas y componentes en Jetpack Compose (Material 3 con la identidad de marca VITAIROS-M).
- `util/`: `Validador` (reglas centralizadas), `Seguridad`, `Recursos` (llamadas y notificaciones).

## Recursos nativos
- **Marcador telefónico** (llamada de un toque a canales de ayuda y persona de confianza).
- **Notificaciones** con permiso en tiempo de ejecución y programación con AlarmManager (check-in diario y aviso 2 horas antes de una cita).

## Cómo ejecutar
1. Android Studio con JDK 17. Abrir la carpeta del proyecto y esperar el Gradle Sync.
2. Ejecutar en un emulador o dispositivo con API 24+.
3. Probar con el botón **Ingresar como Usuario Demo** (demo@vitairos.cl / demo123).
4. Para ver el protocolo de crisis, escribe una frase como "no quiero vivir" en el chat o en la nota del check-in (solo para pruebas).

## Marca
Colores, gradiente y logo según el *Manual de identidad visual VITAIROS-M v3.0*. El logo se usa como imagen, sin reescribirlo. La tipografía Outfit no está incluida: se usa la fuente del sistema.
