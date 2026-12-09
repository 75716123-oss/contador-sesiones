# Contador de sesiones para entrenadores

Aplicación web (y Android) para que un entrenador personal lleve el conteo de las sesiones de sus clientes sin perder el rastro de nada.

## Qué incluye
- **Clientes:** resumen general con porcentaje de avance, contador, calendario y análisis por cliente (constancia, ausencias, probabilidades y gráficas, con lectura en voz alta).
- **Faltas y permisos:** faltas descontadas, faltas con aviso y permisos por emergencia que no descuentan; hora, entrenamiento y motivo en cada registro.
- **Viajes y renovación:** pausa por viaje, aviso de renovar el abono y cierre con cuadro de cumplimiento.
- **Documentos:** acuerdo de compromiso, anamnesis (con edad, peso y talla) y frases (999) para estados.
- **Herramientas:** cronómetro, descanso, intervalos, contador de repeticiones, metrónomo, IMC, TMB, macros, agua, hidratación, 1RM, zonas de frecuencia cardíaca, % de grasa y relación cintura-talla.
- 12 estilos de imagen, nombre de gimnasio editable y botones de guardar, copiar y compartir por WhatsApp.

## Versiones
- `smartfit/`: colores amarillo y negro.
- `bioritmo/`: colores verde y negro.

Funcionan sin conexión y se instalan desde el navegador (Chrome > Instalar aplicación; iPhone > Compartir > Añadir a pantalla de inicio).

## Privacidad
No hay servidor ni cuentas: los datos de clientes se guardan **solo en el navegador o la app del dispositivo**. Si borras los datos del navegador o desinstalas la app, se pierden.

## APK de Android
Los APK firmados están en la sección **Releases** de este repositorio.

## Publicar con GitHub Pages
Settings > Pages > Source: *Deploy from a branch* > Branch: `main`, carpeta `/ (root)`.

## Licencia y marcas
Todos los derechos reservados (ver `LICENSE`). La tipografía Poppins se incluye bajo SIL Open Font License (ver `THIRD_PARTY.md`).
SmartFit y BioRitmo son marcas de sus respectivos titulares. Este proyecto es independiente y no está afiliado ni respaldado por ellas.

## Compilar el APK en GitHub (Android)

El repositorio trae el proyecto Android en `android/` y un flujo que compila los dos APK (SmartFit y BioRitmo) en los servidores de GitHub, sin instalar nada.

1. Sube todo el contenido de esta carpeta a tu repositorio (incluida la carpeta oculta `.github`).
2. Entra a **Actions > Compilar APK > Run workflow**.
3. Cuando termine (unos 5 a 8 minutos), abre la ejecución y descarga **apk-contador** al final de la página. Dentro vienen `Contador-SmartFit.apk` y `Contador-BioRitmo.apk`.

**Para que se instale encima de la versión anterior** debes usar la misma clave de firma. En **Settings > Secrets and variables > Actions > New repository secret** crea:

| Nombre | Valor |
|---|---|
| `KEYSTORE_B64` | el contenido de `clave-firma-base64.txt` |
| `KEYSTORE_PASSWORD` | la contraseña de la clave |
| `KEY_ALIAS` | el alias de la clave |
| `KEY_PASSWORD` | la contraseña de la clave |

Sin esos secretos, el flujo crea una clave temporal: el APK se instala, pero Android pedirá desinstalar la versión anterior (y se pierden sus datos). Nunca subas el archivo `.jks` al repositorio.

Si subes una etiqueta que empiece con `v` (por ejemplo `v1.6`), los APK también se publican en **Releases**.
