# Catálogo de Portales y Fuentes de Alquiler de Pisos en España (Foco: Sevilla y Brenes)

> **Última actualización**: 2026-12-23 *(corrección de URLs 404 y advertencia anti-caché)*
> **Objetivo**: Centralizar todas las fuentes activas de alquiler residencial en España, con énfasis especial en **Sevilla capital**, **provincia de Sevilla** y **Brenes**.

> **Regla de verificación estricta de fuentes**:
> - Los agregadores de la sección 2 (**Trovit, Mitula, Nuroa, Nestoria, Waa2, Rentumo, M2bomber, 1001portales**) sirven **únicamente para descubrimiento**, nunca para validar disponibilidad ni incluirse como fuente única en `candidatos.json`.
> - Cada candidato activo debe verificarse directamente en la **ruta exacta enlazada** de un portal primario o web oficial de agencia (`site:<ruta-exacta-del-enlace>`), priorizando siempre la **URL directa del anuncio individual** (`enlace_tipo: "anuncio_directo"`).
> - **Advertencia sobre caché de buscadores**: `search_web` puede devolver fichas antiguas ya retiradas o modificadas (p. ej. estudios de 0 hab. o anuncios de hace meses). Si un anuncio no tiene URL directa individual verificada (`idealista.com/inmueble/<id>/`, `habitaclia.com/alquiler/.../d`), marcarlo como pendiente/no confirmado en vez de darlo por válido a ciegas, y nunca degradar una URL directa existente a un listado de barrio.
> - El estado en la **web oficial de la agencia gestora** (`alquilerseguro.es`, `housfy.com`, `wolorent.com`, `zazume.com`, `sorteinmobiliaria.es`, etc.) prevalece siempre sobre cachés de portales externos: si la agencia indica *"no está disponible"*, *"alquilado"* o *"dado de baja"*, el inmueble pasa a `retirados`.
> - Quedan **excluidas** las plataformas especializadas en alojamiento estudiantil o media estancia (**Livix, Live4Life, Spotahome, HousingAnywhere**), así como enlaces genéricos a portada (`enlace_tipo: "portal_raiz"`).

---

## 1. Grandes portales generalistas (España)

Concentran la mayor parte de la oferta de agencias y particulares.

| Portal | URL | Perfil / Ventajas |
| :--- | :--- | :--- |
| **Idealista** | https://www.idealista.com | Líder absoluto en España y Sevilla. Mejores filtros (larga estancia, mascotas, particulares, mapa por calle) y alertas instantáneas. |
| **Fotocasa** | https://www.fotocasa.es | Segundo gran portal nacional. Alto volumen en Sevilla capital y pueblos; filtro específico para particulares. |
| **Pisos.com** | https://www.pisos.com | Portal del grupo Vocento. Buena cobertura en capitales y municipios medianos de la provincia. |
| **Habitaclia** | https://www.habitaclia.com | Del mismo grupo que Fotocasa. Aunque más fuerte en el arco mediterráneo, indexa bastante oferta de agencias en Sevilla y Brenes. |
| **Yaencontre** | https://www.yaencontre.com | Portal nacional con presencia consolidada en Andalucía y filtro de particulares. |
| **Indomio** | https://www.indomio.es | Portal del grupo Immobiliare.it en crecimiento en España; incluye agencias locales de Sevilla y Brenes. |
| **Tucasa** | https://www.tucasa.com | Portal clásico respaldado por Prensa Ibérica. |
| **Enalquiler** | https://www.enalquiler.com | **100 % especializado en alquiler** (sin anuncios de compraventa). Buen canal para particulares. |
| **Hogaria** | https://www.hogaria.net | Portal inmobiliario español secundario; ocasionalmente publica viviendas de particulares y pequeñas agencias. |
| **Globaliza** | https://www.globaliza.com | Portal inmobiliario histórico español para compraventa y alquiler. |
| **Ventadepisos** | https://www.ventadepisos.com | Portal generalista secundario que replica oferta de diversas agencias. |

---

## 2. Agregadores / Meta-buscadores

Rastrean y agrupan anuncios procedentes de cientos de portales y webs de pequeñas agencias locales.

| Agregador | URL | Notas |
| :--- | :--- | :--- |
| **Trovit** | https://casas.trovit.es | Uno de los mayores meta-buscadores de clasificados en España. |
| **Mitula** | https://www.mitula.com | Agrega resultados de agencias pequeñas y portales secundarios. |
| **Nuroa** | https://www.nuroa.es | Agregador hermano de Mitula. |
| **Nestoria** | https://www.nestoria.es | Agregador hermano de Mitula/Trovit (grupo Lifull Connect). |
| **Waa2** | https://casas.waa2.es | Meta-buscador con histórico de precios y anuncios de Brenes y Sevilla. |
| **1001portales** | https://www.1001portales.com | Agregador vertical español de portales inmobiliarios. |

---

## 3. Clasificados, particulares y redes locales

Útiles para localizar propietarios directos sin comisiones ni gestión de agencia (extremar precaución frente a estafas: nunca enviar fianza ni señal antes de visitar).

| Fuente | URL | Notas |
| :--- | :--- | :--- |
| **Milanuncios** | https://www.milanuncios.com | Muy usado por particulares tradicionales en pueblos de Sevilla (como Brenes). |
| **Wallapop (Inmobiliaria)** | https://es.wallapop.com/inmobiliaria | Chat directo con propietarios; incluye alquileres en Brenes y Sevilla. |
| **Facebook Marketplace y grupos locales** | https://www.facebook.com/marketplace | Buscar grupos como *"Alquiler pisos Sevilla particulares"*, *"Alquiler Brenes"*, *"Vega del Guadalquivir alquileres"*. |
| **Tablón de Anuncios** | https://www.tablonanuncios.com | Tablón clásico de anuncios clasificados gratuitos. |

---

## 4. Proptechs y plataformas de alquiler digital

| Plataforma | URL | Notas |
| :--- | :--- | :--- |
| **Wolo** | https://www.wolo.es | Alquiler digital directo entre propietarios e inquilinos verificados. |
| **Housfy** | https://housfy.com | Gestión digitalizada de alquileres en Sevilla. |
| **Zazume** | https://www.zazume.com | Plataforma digital de alquiler (frecuente en anuncios de Brenes/Sevilla; revisar condiciones de seguro, garantías y duración del contrato). |
| **Alquiler Seguro** | https://www.alquilerseguro.es/viviendas?provincia=SEVILLA | Gestión integral con estudio de solvencia (presencia habitual en Macarena y Sevilla capital). *(Nota: la antigua ruta `/alquiler-pisos-sevilla` devuelve 404).* |
| **Rentger** | https://www.rentger.com | Plataforma de gestión de alquileres que publica cartera propia/asociada. |

---

## 5. Inmobiliarias locales de Brenes y Sevilla con web propia

### 5.1 Brenes y comarca (Vega del Guadalquivir)
| Agencia / Fuente | URL / Contacto | Notas |
| :--- | :--- | :--- |
| **Sorte Gestiones Inmobiliarias** | https://www.sorteinmobiliaria.es/inmobiliaria-brenes-sevilla-alqu.html | C/ Blas Infante, 76, Local 1B, Brenes (Tel.: 854 78 00 39 / 955 196 329). Principal agencia local con cartera de alquiler en Brenes. *(Nota: `/alquiler.php` devuelve 404).* |
| **Alvamen Consultores** | C/ Nuestra Señora del Rosario, Brenes | Agencia/consultora local habitual en portales como Habitaclia para Brenes. |
| **Agencias de La Rinconada / San José** | Idealista / Fotocasa / webs locales | Cubren también municipios limítrofes como Brenes. |

### 5.2 Sevilla capital y provincia
| Agencia | URL | Notas |
| :--- | :--- | :--- |
| **Sevilla 2000 Inmobiliaria** | https://www.sevilla-2000.com | Varias oficinas en capital y Sevilla Este. |
| **InmoAndal** | https://www.inmoandal.com | Enfocada en Sevilla capital y provincia. |
| **Cambalache Inmobiliaria** | https://www.cambalacheinmobiliaria.com | Especializada en Centro y Nervión. |
| **Laregar Asesores Inmobiliarios** | https://www.laregar.es | Cartera en barrios como Felipe II, Reina Mercedes, etc. |
| **Inmobiliaria Suárez** | https://www.inmobiliaria-suarez.es | Agencia tradicional de Sevilla capital. |
| **RGMFincas** | https://www.rgmfincas.com | Cartera local actualizada en web propia. |
| **Tecnocasa Sevilla** | https://www.tecnocasa.es | Amplia red de oficinas por barrios en Sevilla. |
| **Redpiso Sevilla** | https://www.redpiso.es | Red con oficinas en barrios como Los Remedios y otros distritos. |
| **Donpiso Sevilla** | https://www.donpiso.com | Red nacional con oficinas locales en Sevilla. |
| **Engel & Völkers Sevilla** | https://www.engelvoelkers.com | Orientada a gama media-alta / alta (poco probable < 800 €). |

---

## 6. Vivienda pública, protegida y servicers bancarios (Sevilla y Andalucía)

| Organismo / Portal | URL | Notas |
| :--- | :--- | :--- |
| **Emvisesa (Ayto. Sevilla)** | https://www.emvisesa.org | VPO y programa *Alquila Sevilla* (requiere inscripción en el Registro Municipal de Demandantes de Vivienda Protegida). |
| **Junta de Andalucía (Vivienda / AVRA / PIMA)** | https://www.juntadeandalucia.es/organismos/fomentoarticulaciondelterritorioyvivienda.html | Programa PIMA (intermediación en alquiler), Registro de Demandantes y convocatorias de ayudas (*Bono Alquiler Joven*). |
| **Solvia** | https://www.solvia.es | Servicer inmobiliario bancario con cartera de alquiler puntual. |
| **Aliseda Inmobiliaria** | https://www.alisedainmobiliaria.com | Activos bancarios y fondos. |
| **Haya Real Estate** | https://www.haya.es | Cartera bancaria ocasional en provincia. |
| **Servihabitat** | https://www.servihabitat.com | Activos inmobiliarios y alquiler ocasional. |

---

## 7. Portales internacionales y de media estancia *(revisar que NO sean solo temporada)*

| Portal | URL | Notas |
| :--- | :--- | :--- |
| **Kyero** | https://www.kyero.com | Enfocado a compradores/inquilinos internacionales en España. |
| **ThinkSpain** | https://www.thinkspain.com | Oferta inmobiliaria orientada a expatriados en España. |
| **Spotahome** | https://www.spotahome.com | Frecuentemente orientado a media estancia/temporada — filtrar estrictamente. |
| **HousingAnywhere** | https://www.housinganywhere.com | Habitual para estudiantes/expats — filtrar contratos no temporales. |
| **Live4Life** | https://www.live4life.com | Especializado en estudiantes en Sevilla (normalmente descartado por ser temporada). |

---

## 8. Enlaces directos de búsqueda prefiltrada (Brenes y Sevilla)

### Brenes (Sevilla)
- **Idealista (Brenes, alquiler)**: https://www.idealista.com/alquiler-viviendas/brenes-sevilla/
- **Fotocasa (Brenes, alquiler)**: https://www.fotocasa.es/es/alquiler/viviendas/brenes/todas-las-zonas/l
- **Trovit (Brenes, alquiler)**: https://casas.trovit.es/alquiler-brenes
- **Wallapop (Brenes, alquiler)**: https://es.wallapop.com/inmobiliaria/alquilar-casa/brenes
- **Habitaclia (Brenes, alquiler)**: https://www.habitaclia.com/alquiler/viviendas/sevilla-provincia/brenes/s
- **Sorte Inmobiliaria (alquileres Brenes)**: https://www.sorteinmobiliaria.es/inmobiliaria-brenes-sevilla-alqu.html

### Sevilla capital (< 800 € / ≥ 2 hab.)
- **Idealista (Sevilla capital, ordenado por precio ascendente)**: https://www.idealista.com/alquiler-viviendas/sevilla-sevilla/?ordenado-por=precios-asc
- **Idealista (Sevilla capital, larga temporada ordenado por precio)**: https://www.idealista.com/alquiler-viviendas/sevilla-sevilla/con-alquiler-de-larga-temporada/?ordenado-por=precios-asc
- **Idealista (Macarena, 2 hab.)**: https://www.idealista.com/alquiler-viviendas/sevilla/macarena/con-de-dos-dormitorios/
- **Idealista (Macarena - Pío XII)**: https://www.idealista.com/alquiler-viviendas/sevilla/macarena/pio-xii/
- **Idealista (San Jerónimo)**: https://www.idealista.com/alquiler-viviendas/sevilla/san-jeronimo/san-jeronimo/
- **Idealista (Pino Montano)**: https://www.idealista.com/alquiler-viviendas/sevilla/macarena/pino-montano/
- **Idealista (Bellavista)**: https://www.idealista.com/alquiler-viviendas/sevilla/bellavista-jardines-de-hercules/bellavista/
- **Idealista (Este - Alcosa - Torreblanca)**: https://www.idealista.com/alquiler-viviendas/sevilla/este-alcosa-torreblanca/
- **Idealista (Cerro - Amate)**: https://www.idealista.com/alquiler-viviendas/sevilla/cerro-amate/
- **Habitaclia (Tiro de Línea)**: https://www.habitaclia.com/alquiler/viviendas/sevilla-provincia/sevilla-capital/sur/tiro-de-linea/s
- **Alquiler Seguro (Sevilla provincia)**: https://www.alquilerseguro.es/viviendas?provincia=SEVILLA
- **Enalquiler (Sevilla, 2 hab.)**: https://www.enalquiler.com/alquilar/alquiler-piso-2-habitaciones-sevilla_2_46424_43.html
- **Indomio (Sevilla, 2 hab.)**: https://www.indomio.es/alquiler-pisos/sevilla/dos-habitaciones/
