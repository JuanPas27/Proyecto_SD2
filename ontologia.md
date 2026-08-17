# Ontología del sistema (camera_ontology)

## 1. Información General
| Propiedad | Valor |
|-----------|-------|
| **Nombre de la ontología** | `camera_ontology` |
| **Propósito** | Definir el vocabulario compartido entre el orquestador (Java) y los agentes cámara (Python) para la comunicación FIPA-ACL. |
| **Agentes** | Orquestador (Java), Puente (Python), Agentes Cámara (Python/SPADE-BDI) |
| **Protocolo de comunicación** | FIPA-ACL sobre XMPP (puente y cámaras) y sockets TCP (entre Java y puente) |
---

## 2. Definiciones

### 2.1. CameraState

Representa el estado completo de una cámara en un momento dado.

| Atributo | Tipo | Descripción |
|----------|------|-------------|
| `state` | boolean | `true` = cámara disponible, `false` = cámara no disponible |
| `fire` | boolean | `true` = fuego detectado, `false` = sin fuego |
| `points` | float | Puntaje de detección de persona (0.0 - 10.0). `0` = sin persona, `>0` = persona detectada con ese nivel de confianza |

**Representaciones:**

| Lenguaje | Formato | Ejemplo |
|----------|---------|---------|
| AgentSpeak (Python) | `estado(Fuego, Score, CamaraOk)` | `estado(false, 8, true)` |
| JSON (Java) | `{"state": bool, "fire": bool, "points": float}` | `{"state":"true","fire":"false","points":"8.0"}` |

### 2.2. Task

Representa la tarea asignada a una cámara.

| Atributo | Tipo | Descripción |
|----------|------|-------------|
| `type` | string | Tipo de tarea: `"fire"`, `"person"`, `"none"` |

| Valor en Java | Comando en Python (FIPA) | Creencias en AgentSpeak |
|---------------|--------------------------|--------------------------|
| `"fire"` | `detecta_fuego` | `tarea_actual("detecta_fuego")` |
| `"person"` | `detecta_persona` | `tarea_actual("detecta_persona")` |
| `"none"` | `none` | `tarea_actual("ninguna")` |

---

## 3. Acciones

### 3.1. GET_STATE

Solicita el estado completo de una cámara.

| Parámetro | Tipo | Descripción |
|-----------|------|-------------|
| `cameraId` | string | JID de la cámara (ej. `monitor1@192.168.0.202`) |

| Mensaje FIPA-ACL | Contenido |
|------------------|-----------|
| `request` | `GET_STATE` |

**Respuesta esperada:** `CameraState`

### 3.2. SET_TASK

Asigna una tarea a una cámara.

| Parámetro | Tipo | Descripción |
|-----------|------|-------------|
| `cameraId` | string | JID de la cámara |
| `task` | string | `"detecta_fuego"`, `"detecta_persona"`, `"none"` |

| Mensaje FIPA-ACL | Contenido |
|------------------|-----------|
| `request` | `SET_TASK <task>` |

**Respuesta esperada:** `agree`

### 3.3. DEACTIVATE_ALARM

Desactiva la alarma de fuego en una cámara.

| Parámetro | Tipo | Descripción |
|-----------|------|-------------|
| `cameraId` | string | JID de la cámara |

| Mensaje FIPA-ACL | Contenido |
|------------------|-----------|
| `request` | `DEACTIVATE_ALARM` |

**Respuesta esperada:** `agree`

---

## 4. Performativos FIPA-ACL

| Performative | Uso | Descripción |
|--------------|-----|-------------|
| `request` | Java → Puente → Cámara | Solicita una acción o información |
| `inform` | Cámara → Puente → Java | Envía información (estado, respuesta) |
| `agree` | Cámara → Puente → Java | Confirma que acepta una tarea |
| `failure` | Cámara → Puente → Java | Reporta que no pudo ejecutar una acción |

---

## 5. Mapeo entre Representaciones

### 5.1. Estado de la Cámara

| AgentSpeak (Python) | JSON (Java) |
|---------------------|-------------|
| `estado(false, 8, true)` | `{"state":"true","fire":"false","points":"8.0"}` |
| `estado(true, 0, true)` | `{"state":"true","fire":"true","points":"0.0"}` |
| `estado(false, 0, false)` | `{"state":"false","fire":"false","points":"0.0"}` |

### 5.2. Comandos y Tareas

| Java (InformarTareas) | Python (FIPA) | AgentSpeak (Creencias) |
|-----------------------|---------------|-------------------------|
| `"fire"` | `detecta_fuego` | `tarea_actual("detecta_fuego")` |
| `"person"` | `detecta_persona` | `tarea_actual("detecta_persona")` |
| `"none"` | `set_task_none` | `tarea_actual("ninguna")` |

### 5.3. Flujo de Mensajes

| Origen → Destino | Comando | Contenido |
|------------------|---------|-----------|
| Java → Puente | `GET_STATE monitor1@...` | Texto plano |
| Puente → Cámara | `GET_STATE` | FIPA-ACL `request` |
| Cámara → Puente | `estado(false, 8, true)` | FIPA-ACL `inform` |
| Puente → Java | `{"state":"true","fire":"false","points":"8.0"}` | JSON |
| Java → Puente | `SET_TASK monitor1@... detecta_fuego` | Texto plano |
| Puente → Cámara | `SET_TASK detecta_fuego` | FIPA-ACL `request` |
| Cámara → Puente | `estado(true, 8, true)` | FIPA-ACL `inform` |
| Puente → Java | `{"state":"true","fire":"true","points":"8.0"}` | JSON |

---