# Catálogo de Portales y Fuentes de Alquiler de Pisos en España (Foco: Sevilla Capital, Brenes y Municipios Conectados)

> **Última actualización**: 2026-12-30 *(ampliado catálogo de portales, proptechs y agencias locales + guía de búsqueda efectiva `search_web` por plataforma)*
> **Objetivo**: Centralizar todas las fuentes activas de alquiler residencial en España, con énfasis especial en **Sevilla capital**, **Brenes**, **La Rinconada / San José de la Rinconada**, **Cantillana**, **Tocina / Los Rosales**, **Lora del Río**, **Utrera**, **Arahal (El Arahal)**, **Benacazón**, **Villanueva del Ariscal** y **Olivares**.

> **Regla de verificación estricta de fuentes**:
> - Los agregadores de la sección 2 (**Trovit, Mitula, Nuroa, Nestoria, Waa2, Rentumo, M2bomber, 1001portales**) sirven **únicamente para descubrimiento**, nunca para validar disponibilidad ni incluirse como fuente única en `candidatos.json`.
> - Cada candidato activo debe verificarse directamente en la **ruta exacta enlazada** de un portal primario o web oficial de agencia (`site:<ruta-exacta-del-enlace>`), priorizando siempre la **URL directa del anuncio individual** (`enlace_tipo: "anuncio_directo"`).
> - **Cobertura de habitaciones y estado**: buscar siempre pisos/apartamentos/casas de **≥ 1 habitación** (1, 2, 3+ hab.; excluir solo estudios de 0 hab. sin dormitorio independiente), tanto **amueblados** como **sin amueblar (`no-amueblado`)**.
> - **Búsqueda dual y protección anti-falso-retiro universal (TODOS los portales primarios)**: en Idealista, Fotocasa, Habitaclia, Pisos.com, Yaencontre, Indomio, Enalquiler, Tucasa, Hogaria, Globaliza, Ventadepisos, Milanuncios, Wallapop y webs de agencias/proptechs (`alquilerseguro.es`, `wolorent.com`, `zazume.com`, `housfy.com`, `sorteinmobiliaria.es`, etc.), buscar siempre tanto en rutas de **ficha individual** como en **listados de municipio/barrio/calle** (cubriendo `1, 2, 3+` hab., tanto amueblados como sin amueblar / `no-amueblado`). Si una URL directa no aparece indexada aún en Google (0 resultados sin mensaje explícito de baja/eliminado), comprobar respaldo en el listado vivo del municipio/calle del mismo portal y en la agencia gestora antes de darlo por retirado.
> - **Advertencia sobre caché de buscadores**: `search_web` puede devolver fichas antiguas ya retiradas o modificadas, o bien retrasar la indexación de fichas `/d` recién publicadas. Se prioriza siempre `anuncio_directo`; solo si el anuncio recién publicado se confirma en el listado vivo de un portal primario (con calle/zona, precio `< 800 €`, hab. `≥ 1` y m² coincidentes, y sin constar no disponible en la agencia gestora) se permite incorporarlo provisionalmente como `busqueda_portal` para actualizarlo a `anuncio_directo` en cuanto se indexe. Nunca degradar una URL directa existente a un listado de barrio.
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
| **SpainHouses** | https://www.spainhouses.net/es/alquiler/viviendas/sevilla-provincia/ | Portal nacional/internacional con anuncios de particulares y agencias en Sevilla capital y provincia. |
| **Properstar** | https://www.properstar.es/espana/sevilla/alquilar/piso-casa | Portal internacional (ListGlobally) que agrega y publica oferta de redes de agencias españolas en Sevilla. |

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
| **Departicular** | https://www.departicular.com | Portal especializado en trato directo con propietarios particulares (sin comisión de agencia). |
| **Clasf** | https://www.clasf.es | Tablón de clasificados de particulares *(solo descubrimiento; verificar siempre en fuente primaria antes de añadir)*. |
| **Locanto** | https://www.locanto.es | Clasificados gratuitos locales *(solo descubrimiento; verificar siempre en fuente primaria antes de añadir)*. |

---

## 4. Proptechs y plataformas de alquiler digital

| Plataforma | URL | Notas |
| :--- | :--- | :--- |
| **Wolo** | https://www.wolo.es | Alquiler digital directo entre propietarios e inquilinos verificados. |
| **Housfy** | https://housfy.com | Gestión digitalizada de alquileres en Sevilla. |
| **Zazume** | https://www.zazume.com | Plataforma digital de alquiler (frecuente en anuncios de Brenes/Sevilla; revisar condiciones de seguro, garantías y duración del contrato). |
| **Alquiler Seguro** | https://www.alquilerseguro.es/viviendas?provincia=SEVILLA | Gestión integral con estudio de solvencia (presencia habitual en Macarena y Sevilla capital). *(Nota: la antigua ruta `/alquiler-pisos-sevilla` devuelve 404).* |
| **Rentger** | https://www.rentger.com | Plataforma de gestión de alquileres que publica cartera propia/asociada. |
| **Testa Homes (antes Testa Residencial)** | https://www.testahomes.com | Plataforma de alquiler institucional (build-to-rent y residencial gestionado) con stock en Sevilla *(antes `testaresidencial.com`)*. |
| **Alquiler Protegido** | https://www.alquilerprotegido.es | Red de intermediación y gestión de alquiler garantizado con delegación en Sevilla. |
| **Vivia Homes** | https://www.viviahomes.com | Operador institucional de vivienda en alquiler (build-to-rent) en España *(nota: `vivia.es` no resuelve; actualmente sin promociones activas en Sevilla)*. |

---

## 5. Inmobiliarias locales de Brenes y Sevilla con web propia

### 5.1 Brenes y comarca (Vega del Guadalquivir)
| Agencia / Fuente | URL / Contacto | Notas |
| :--- | :--- | :--- |
| **Sorte Gestiones Inmobiliarias** | https://www.sorteinmobiliaria.es/inmobiliaria-brenes-sevilla-alqu.html | C/ Blas Infante, 76, Local 1B, Brenes (Tel.: 854 78 00 39 / 955 196 329). Principal agencia local con cartera de alquiler en Brenes. *(Nota: `/alquiler.php` devuelve 404).* |
| **Alvamen Consultores** | C/ Nuestra Señora del Rosario, Brenes | Agencia/consultora local habitual en portales como Habitaclia para Brenes. |
| **Agencias de La Rinconada / San José** | Idealista / Fotocasa / webs locales | Cubren también municipios limítrofes como Brenes. |
| **Hogarcesa Inmobiliaria** | https://www.hogarcesainmobiliaria.com | Agencia de referencia en San José de la Rinconada y La Rinconada. |
| **Vico Inmobiliaria** | https://www.vicoinmobiliaria.com | Área de influencia en La Rinconada, Brenes y Cantillana (Vega del Guadalquivir). |
| **Inmobiliaria Casanova** | https://www.inmocasanova.org | Especialistas en alquiler y venta en Lora del Río y comarca. |
| **AC Inmobiliaria Lora** | https://www.acinmobiliarialora.es | Cartera local de pisos, casas, oficinas y locales en Lora del Río. |

### 5.1b Campiña y Aljarafe (Utrera, Arahal, Villanueva del Ariscal, Olivares, Benacazón)
| Agencia / Fuente | URL / Contacto | Notas |
| :--- | :--- | :--- |
| **Aruncy Inmobiliaria** | https://www.aruncy.com | Delegación y cartera activa de alquiler y venta en Utrera. |
| **Doss Inmobiliaria** | https://www.dossinmobiliaria.com | Agencia con presencia habitual en portales y web propia en Utrera. |
| **Inmobiliaria Utrera Online** | https://www.inmobiliariautreraonline.com | Portal/agencia local especializada exclusivamente en Utrera. |
| **Inmobiliaria Centro Utrera** | https://www.utrerainmobiliaria.com | Cartera residencial y rústica en Utrera. |
| **Arahal Inmobiliaria** | https://arahalinmobiliaria.es | Agencia local con pisos, casas y solares en Arahal. |
| **Aljasol Inmobiliaria** | https://www.aljasol.com | Especialistas en el Aljarafe (Villanueva del Ariscal, Olivares, Benacazón, Bormujos). |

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
| **Hogalia Soluciones** | https://www.hogaliasoluciones.com | Agencia con fuerte rotación en Sevilla capital (Nervión, Macarena, Centro, Triana; dominio real `hogaliasoluciones.com`). |
| **Gilmar Sevilla** | https://www.gilmar.es | Cartera de alquiler de larga duración en Sevilla capital (incluye fichas < 800 € puntuales como C/ Resolana). |
| **RE/MAX España** | https://www.remax.es | Red de oficinas con cartera en Nervión, Macarena, Triana y Casco Antiguo. |
| **Century 21** | https://www.century21.es | Red internacional con agentes de alquiler residencial en Sevilla. |
| **Alfa Inmobiliaria** | https://www.alfainmo.com | Red nacional con oficinas en Sevilla y provincia (incl. Alfa San José). |
| **Look & Find** | https://www.lookandfind.es | Buscador y red de agencias de alquiler en Sevilla. |
| **Inmobiliaria Carmen Segura** | Bellavista (Idealista / Yaencontre) | Agencia local recurrente con pisos de 1–2 hab. en Bellavista (< 800 €). |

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

## 8. Enlaces directos de búsqueda prefiltrada (Sevilla, Brenes y municipios conectados)

### Brenes (Sevilla)
- **Idealista (Brenes, alquiler)**: https://www.idealista.com/alquiler-viviendas/brenes-sevilla/
- **Fotocasa (Brenes, alquiler)**: https://www.fotocasa.es/es/alquiler/viviendas/brenes/todas-las-zonas/l
- **Trovit (Brenes, alquiler)**: https://casas.trovit.es/alquiler-brenes
- **Wallapop (Brenes, alquiler)**: https://es.wallapop.com/inmobiliaria/alquilar-casa/brenes
- **Habitaclia (Brenes, alquiler)**: https://www.habitaclia.com/alquiler/viviendas/sevilla-provincia/brenes/s
- **Sorte Inmobiliaria (alquileres Brenes)**: https://www.sorteinmobiliaria.es/inmobiliaria-brenes-sevilla-alqu.html

### Sevilla capital (< 800 € / ≥ 1 hab.)
- **Idealista (Sevilla capital, ordenado por precio ascendente)**: https://www.idealista.com/alquiler-viviendas/sevilla-sevilla/?ordenado-por=precios-asc
- **Idealista (Sevilla capital, 1 hab.)**: https://www.idealista.com/alquiler-viviendas/sevilla-sevilla/con-de-un-dormitorio/
- **Fotocasa (Sevilla capital, 1 hab.)**: https://www.fotocasa.es/es/alquiler/viviendas/sevilla-capital/1-habitacion/l
- **Indomio (Sevilla, todos)**: https://www.indomio.es/alquiler-pisos/sevilla/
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

### Municipios añadidos (Vega, Campiña y Aljarafe)
- **La Rinconada / San José de la Rinconada**: [Idealista](https://www.idealista.com/alquiler-viviendas/la-rinconada-sevilla/) · [Fotocasa](https://www.fotocasa.es/es/alquiler/viviendas/la-rinconada/)
- **Cantillana**: [Idealista](https://www.idealista.com/alquiler-viviendas/cantillana-sevilla/) · [Habitaclia](https://www.habitaclia.com/alquiler-en-cantillana.htm)
- **Tocina / Los Rosales**: [Idealista](https://www.idealista.com/alquiler-viviendas/tocina-sevilla/)
- **Lora del Río**: [Idealista](https://www.idealista.com/alquiler-viviendas/lora-del-rio-sevilla/) · [Fotocasa](https://www.fotocasa.es/es/alquiler/viviendas/lora-del-rio/todas-las-zonas/l)
- **Utrera**: [Idealista](https://www.idealista.com/alquiler-viviendas/utrera-sevilla/) · [Fotocasa](https://www.fotocasa.es/es/alquiler/viviendas/utrera/)
- **Arahal (El Arahal)**: [Idealista](https://www.idealista.com/alquiler-viviendas/arahal-sevilla/)
- **Benacazón**: [Idealista](https://www.idealista.com/alquiler-viviendas/benacazon-sevilla/)
- **Villanueva del Ariscal**: [Idealista](https://www.idealista.com/alquiler-viviendas/villanueva-del-ariscal-sevilla/)
- **Olivares**: [Idealista](https://www.idealista.com/alquiler-viviendas/olivares-sevilla/)

---

## 9. Matriz de conexiones de transporte público a Sevilla (Cercanías / Bus y tiempos estimados)

| Municipio | Líneas de Cercanías / Tren y Bus | Tiempo aproximado a Sevilla |
| :--- | :--- | :--- |
| **Sevilla capital** | Red urbana TUSSAM / Metro L1 / Cercanías | 10–20 min al centro según barrio |
| **La Rinconada / San José de la Rinconada** | Cercanías C-1 (y C-3) · Bus M-111, M-112, M-115 | C-1: 10–15 min · Bus: 30–40 min |
| **Brenes** | Cercanías C-1 · Bus M-216 | C-1: 20–25 min · Bus: 50–60 min |
| **Utrera** | Cercanías C-1 · Bus M-221 | C-1: 25–30 min · Bus: 35–45 min |
| **Cantillana** | Cercanías C-1 y C-3 · Bus interurbano (Autocares Paulino) | C-1: 28–33 min · Bus: 40–55 min |
| **Tocina / Los Rosales** | Cercanías C-1 y C-3 (est. Los Rosales) · Bus interurbano (Monbus) | C-1/C-3: 30–35 min · Bus: 45–50 min |
| **Villanueva del Ariscal** | Cercanías C-5 (est. Villanueva del Ariscal y Olivares) · Bus M-166, M-167 | C-5: 35–40 min · Bus: 30–35 min |
| **Olivares** | Cercanías C-5 (est. Villanueva del Ariscal y Olivares) · Bus M-175 | C-5: 35–40 min · Bus: 35–45 min |
| **Arahal (El Arahal)** | Renfe Media Distancia (directo) · Bus interurbano (Monbus) | Tren MD: 36–45 min · Bus: 45–60 min |
| **Lora del Río** | Cercanías C-1 · Bus interurbano (Monbus) | C-1: 39–55 min · Bus: 60–75 min |
| **Benacazón** | Cercanías C-5 · Bus M-168 (y circular M-102) | C-5: 45–50 min · Bus: 35–55 min |

---

## 10. Estrategia de búsqueda efectiva por plataforma (`search_web`)

Para evitar que Google/Gemini devuelva respuestas genéricas en lugar de anuncios concretos y para no perder portales secundarios:

- **Consultas cortas y limpias**: evitar rangos numéricos tipo `600..799`, cadenas largas de `OR` (> 3–4 términos) o múltiples operadores negativos (`-temporada -estudiantes`), ya que suelen degradar la respuesta a recomendaciones generales.
- **Búsqueda dual obligatoria** (ficha individual + listado de municipio/barrio/calle) en bloques de 1–3 dominios por llamada:
  - **Idealista**: `site:idealista.com/inmueble/` + `site:idealista.com/alquiler-viviendas/<municipio>-sevilla/` y `/sevilla/<distrito>/` (incl. `con-de-un-dormitorio`, `con-de-dos-dormitorios`, `con-alquiler-de-larga-temporada`).
  - **Fotocasa**: `site:fotocasa.es/es/alquiler/vivienda/<municipio>/` (singular, incl. `/no-amueblado/`, `/amueblado/`) + `site:fotocasa.es/es/alquiler/viviendas/<municipio>/` (plural).
  - **Habitaclia**: `site:habitaclia.com/alquiler/` (fichas `/d`: `/piso/`, `/bajo/`, `/apartamento/`, `/casa/`) + `site:habitaclia.com/alquiler-en-<municipio>.htm` y `/alquiler/viviendas/sevilla-provincia/<municipio>/s`.
  - **Pisos.com**: `site:pisos.com/alquilar/` + `site:pisos.com/alquiler/`.
  - **Yaencontre**: `site:yaencontre.com/alquiler/piso/` + `/alquiler/casa/` + `/alquiler/pisos/` + `/p/pisos/alquiler/sevilla/particulares`.
  - **Indomio**: `site:indomio.es/anuncios/` + `site:indomio.es/alquiler-pisos/`.
  - **Enalquiler**: `site:enalquiler.com/alquiler_piso_` + `/alquiler_apartamento_` + `/alquilar/`.
  - **Portales secundarios, nuevos y clasificados** (`tucasa.com`, `hogaria.net`, `globaliza.com`, `ventadepisos.com`, `spainhouses.net`, `properstar.es`, `departicular.com`, `milanuncios.com`, `es.wallapop.com`): lanzar en bloques pequeños de 1–3 dominios para que Google no oculte resultados de portales menores.
  - **Proptechs y agencias locales con web propia** (`alquilerseguro.es`, `wolorent.com`, `zazume.com`, `housfy.com`, `alquilerprotegido.es`, `testahomes.com`, `hogaliasoluciones.com`, `gilmar.es`, `remax.es`, `alfainmo.com`, `sorteinmobiliaria.es`, `aruncy.com`, `dossinmobiliaria.com`, `aljasol.com`, `hogarcesainmobiliaria.com`, `vicoinmobiliaria.com`, `inmocasanova.org`, `arahalinmobiliaria.es`): verificar tanto altas nuevas como avisos de *"no está disponible"* / *"alquilado"*.
- **Cobertura de precios y dormitorios**: buscar siempre tanto `1 hab.` como `2+ hab.`, y tanto `amueblado` como `sin amueblar` (`no-amueblado`), usando precios concretos en queries separadas si hace falta (ej. `"650 €"`, `"700 €"`, `"750 €"`).
