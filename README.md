# WIM 100 · Postulación y evaluación de candidatas

Aplicación Android que digitaliza el proceso del programa **WIM 100** de DYM
Cyber: registrar postulaciones, revisar antecedentes, aplicar la matriz de
evaluación, evitar evaluaciones duplicadas, dejar trazabilidad y consolidar
resultados para que Dirección resuelva.

**Microservicio (backend):** <https://github.com/aguboeri/wim100backend>

> MVP académico del ramo DSY1105 (Duoc UC). No es un sistema productivo y
> **todos los datos son ficticios**: no hay nombres, correos, teléfonos, CV ni
> perfiles reales. Las identidades de prueba se generan con una API pública de
> datos falsos.

## Integrantes

| Nombre | Usuario de GitHub |
|---|---|
| Agustín Boeri | aguboeri |
| Danae Aliante | danaealiante |

## Qué hace la aplicación

- **Dos perfiles.** La *Evaluadora* registra postulaciones y las valora.
  *Dirección* consulta el ranking y resuelve. Entrar como Dirección exige
  verificación biométrica.
- **Registro con validación en vivo.** Cada campo muestra su error con ícono y
  mensaje mientras se escribe. Solo se aceptan dominios de correo de prueba.
- **Matriz de evaluación WIM.** Cinco criterios con peso, puntaje de 1 a 5 y
  puntaje ponderado de 0 a 100 calculado en vivo.
- **Justificación obligatoria.** Un puntaje de 1 o 2 no se puede guardar sin una
  explicación escrita.
- **Sin evaluaciones duplicadas.** Una misma evaluadora no puede valorar dos
  veces a la misma postulante, protegido con doble barrera dentro de una
  transacción.
- **Trazabilidad.** Una bitácora registra ingresos, registros, valoraciones,
  intentos duplicados y resoluciones, con autora y hora.
- **Resultados consolidados.** Ranking por promedio, calculado por SQLite.
- **Adjuntar y ver el CV.** PDF de prueba elegido con el selector del sistema y
  previsualizado dentro de la app.
- **Sincronización con el microservicio propio.** El botón *Sincronizar* de la
  lista baja las postulaciones guardadas en MySQL a través de la API REST.
- **Identidades ficticias desde una API externa.** El botón *Generar identidad
  ficticia* del formulario consulta randomuser.me y rellena nombre, correo,
  teléfono y perfil profesional.

## Reglas de negocio

| Regla | Detalle |
|---|---|
| Puntaje por criterio | Entero de 1 a 5 |
| Pesos de la matriz | 25, 20, 20, 20 y 15; deben sumar 100 |
| Puntaje total | Σ(puntaje × peso) ÷ (peso total × 5) × 100 |
| Niveles | Sobresaliente ≥ 85 · Sólida ≥ 70 · En desarrollo ≥ 50 · Insuficiente bajo eso |
| Justificación | Obligatoria (10 caracteres o más) si el puntaje es ≤ 2 |
| Observación general | Entre 20 y 400 caracteres |
| Duplicados | Una valoración por evaluadora y postulante |
| Etapas | Recibida → En revisión → Evaluada (2 valoraciones) → Seleccionada / Descartada |
| Resolución | Solo Dirección, solo sobre una postulación Evaluada |
| Datos de contacto | Correos de prueba, teléfono +56 9 XXXX XXXX, CV en PDF de hasta 5 MB |

## Arquitectura

MVVM con una regla simple: **cada capa habla solo con la siguiente**.

```
Pantalla (Composable)  →  ViewModel (StateFlow)  →  Repositorio  →  DAO  →  Room
       ↑                                               │                     │
       │                                               ↓                     │
       │                                      RepositorioRemoto              │
       │                                     (Retrofit + OkHttp)             │
       │                                               │                     │
       │                          ┌────────────────────┴───────────┐         │
       │                          ↓                                ↓         │
       │              Microservicio propio                 API externa       │
       │              (Spring Boot + MySQL)                randomuser.me     │
       │                                                                     │
       └──────────────── Flow: Room avisa y la pantalla se redibuja ─────────┘
```

Room sigue siendo la fuente de la pantalla; la red es una capa por encima. Si
el microservicio está apagado, `RepositorioRemoto` devuelve una lista vacía en
vez de lanzar una excepción, y la app sigue funcionando con los datos locales.

| Carpeta | Qué contiene |
|---|---|
| `core/dominio` | Etapas, perfiles, niveles y el cálculo del puntaje |
| `core/reglas` | Validadores en Kotlin puro, con pruebas unitarias |
| `core/formato` | Fechas, puntajes y tamaños de archivo |
| `datos/bd` | Entidades Room, DAOs, base de datos y datos de muestra |
| `datos/remoto` | DTOs, interfaces Retrofit, cliente HTTP y mapeadores |
| `datos/acceso` | Repositorios: reglas de datos y transacciones |
| `funciones/…` | Una carpeta por función, con su pantalla y su ViewModel |
| `dispositivo` | Recursos nativos del teléfono |
| `disenio` | Paleta, tipografía, tema y componentes reutilizables |
| `navegacion` | Rutas y grafo de navegación |

Las anotaciones de Room viven en `datos/`, no en el dominio: así `core` no
depende de Android y sus pruebas corren en segundos sin emulador.

## Recursos nativos

| Recurso | Permiso | Dónde se usa |
|---|---|---|
| Selector de documentos + PdfRenderer | Ninguno | Adjuntar y ver el CV |
| Intents de contacto | Ninguno | Llamar, escribir o abrir el perfil |
| Notificaciones locales | `POST_NOTIFICATIONS` (Android 13+) | Aviso al registrar una valoración |
| Verificación biométrica | `USE_BIOMETRIC` (normal) | Ingreso del perfil Dirección |

## API REST

La app consume dos servicios.

### Microservicio propio

Escrito en Spring Boot con MySQL. Repositorio:
<https://github.com/aguboeri/wim100backend>

URL base en el emulador: `http://10.0.2.2:8090/`
(`10.0.2.2` es la dirección con que el emulador alcanza el `localhost` del PC.)

| Método | Ruta | Qué hace |
|---|---|---|
| GET | `/api/postulantes` | Lista todas las postulaciones |
| GET | `/api/postulantes/etapa/{etapa}` | Lista las de una etapa |
| GET | `/api/postulantes/{id}` | Devuelve una postulación |
| POST | `/api/postulantes` | Crea una postulación |
| PUT | `/api/postulantes/{id}` | Edita una postulación |
| PATCH | `/api/postulantes/{id}/etapa` | Cambia la etapa |
| DELETE | `/api/postulantes/{id}` | Elimina una postulación |
| POST | `/api/auth/login` | Valida credenciales con BCrypt |

Códigos de respuesta: `200` correcto, `201` creado, `400` validación fallida,
`401` credenciales inválidas, `404` no encontrada, `409` correo duplicado.

### API externa

`https://randomuser.me/api/` entrega personas ficticias. Se usa en el
formulario para generar identidades de prueba sin inventarlas a mano, y así no
usar datos de personas reales.

## Cómo ejecutar

### La app

1. Clonar el repositorio y abrirlo con Android Studio (versión compatible con
   AGP 9.2).
2. **File → Sync Project with Gradle Files**.
3. Crear o elegir un emulador con API 34 o superior.
4. **Run ▶**. La base de datos se crea sola y se llena con datos de muestra la
   primera vez.
5. Para probar la verificación biométrica en el emulador: Ajustes de Android →
   Seguridad → registrar una huella.

La app funciona sin el backend. Para usar el botón *Sincronizar* hay que
levantarlo.

### El microservicio

1. Levantar MySQL. Con Docker:

   ```
   docker run --name wim100-mysql -e MYSQL_ROOT_PASSWORD=wim2026 \
       -p 3307:3306 -d mysql:8
   ```

2. Clonar <https://github.com/aguboeri/wim100backend>, abrir el `pom.xml` con
   IntelliJ y ejecutar `Wim100BackendApplication`.
3. Queda escuchando en `http://localhost:8090`. La base y las tablas se crean
   solas, y se cargan 6 postulantes y 2 usuarios de prueba
   (`evaluadora` y `direccion`, clave `wim2026`).

## Pruebas unitarias

Clic derecho sobre `app/src/test` → **Run tests**.

| Suite | Qué cubre |
|---|---|
| `ReglasPostulanteTest` | Validadores del formulario |
| `ReglasValoracionTest` | Reglas de la matriz de evaluación |
| `PonderadorWimTest` | Cálculo del puntaje ponderado y los niveles |
| `CasosBordeEp4Test` | Límites exactos de cada regla |
| `MapeadoresTest` | Traducción entre los DTO de red y las entidades Room |
| `RepositorioRemotoTest` | Que un servicio caído no propague excepciones |
| `SincronizacionTest` | Bajada de postulantes sin duplicar por correo |

Las tres últimas usan **MockK** para reemplazar el servicio Retrofit y los DAO
por dobles de prueba, así corren sin red ni base de datos.

## APK firmado y llave de firma

| Archivo | Ubicación en el repositorio |
|---|---|
| Llave de firma | `app/wim100.jks` |
| APK firmado (release) | `app/release/app-release.apk` |

Datos de la llave:

| | |
|---|---|
| Alias | `wim100` |
| Contraseña del almacén | `wim2026` |
| Contraseña de la clave | `wim2026` |
| Validez | 10.000 días |

La configuración de firma está en `app/build.gradle.kts`, en el bloque
`signingConfigs`, y se aplica a la variante `release`:

```kotlin
signingConfigs {
    create("release") {
        storeFile = file("wim100.jks")
        storePassword = "wim2026"
        keyAlias = "wim100"
        keyPassword = "wim2026"
    }
}
```

Para regenerar el APK:

```
gradlew assembleRelease
```

La llave y sus contraseñas se publican aquí porque la pauta de la evaluación
pide entregar el `.jks` junto con el APK. En un proyecto real una llave de
firma nunca se sube a un repositorio: quien la tenga puede publicar
actualizaciones que el sistema acepta como legítimas.

## Tecnologías

**App:** Kotlin · Jetpack Compose · Material 3 · MVVM · Room (SQLite) · KSP ·
Navigation Compose · Coroutines y Flow · BiometricPrompt · Retrofit · OkHttp ·
Gson · JUnit 4 · MockK

**Microservicio:** Java 17 · Spring Boot 3.4 · Spring Data JPA · MySQL 8 ·
Bean Validation · BCrypt · Maven

## Planificación

El trabajo se repartió en un tablero de Trello por historia de usuario, con
tarjetas asignadas a cada integrante.

<https://trello.com/b/B9tkven5/wim-100-app-m%C3%B3vil-dsy1105>

## Créditos

Desarrollado para el caso WIM 100 de DYM Cyber, en el marco de DSY1105 de
Duoc UC. El proyecto guía del docente se usó como referencia de orden y de las
reglas del caso; el código de esta aplicación es propio.
