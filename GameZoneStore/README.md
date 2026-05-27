# GameZone Store - Aplicación E-commerce Android

Aplicación móvil Android de e-commerce enfocada en productos gamer, desarrollada con Java, Firebase y PayPal.

## 🎯 Características Principales

### Autenticación y Autorización
- ✅ Registro de usuarios con Firebase Authentication
- ✅ Inicio de sesión con email y contraseña
- ✅ Recuperación de contraseña
- ✅ Verificación de correo electrónico
- ✅ Dos roles: Usuario y Administrador

### Funcionalidades de Usuario
- ✅ Catálogo de productos con categorías
- ✅ Búsqueda y filtrado de productos
- ✅ Carrito de compras
- ✅ Sistema de favoritos
- ✅ Checkout con PayPal
- ✅ Historial de compras
- ✅ Edición de perfil

### Panel Administrador
- ✅ Dashboard con estadísticas
- ✅ Gestión de productos (CRUD completo)
- ✅ Visualización de pedidos
- ✅ Administración de usuarios
- ✅ Historial de pagos

### Integración API de Tasa de Cambio
- ✅ Conversión automática USD a COP
- ✅ Actualización en tiempo real
- ✅ Visualización en todos los productos

### Pasarela de Pagos
- ✅ Integración con PayPal SDK
- ✅ Cálculo de subtotal, IVA y envío
- ✅ Generación de factura
- ✅ Confirmación de pedido

## 🛠️ Tecnologías Utilizadas

- **Lenguaje**: Java
- **UI**: XML Layouts
- **Base de Datos**: Firebase Firestore (NoSQL)
- **Autenticación**: Firebase Authentication
- **Pasarela de Pago**: PayPal Android SDK
- **API Externa**: ExchangeRate-API (tasa de cambio)
- **Librerías**:
  - Retrofit (llamadas HTTP)
  - Glide (carga de imágenes)
  - Material Design Components
  - CircleImageView
  - Shimmer (loading effects)

## 📋 Requisitos Previos

1. **Android Studio** (versión Arctic Fox o superior)
2. **JDK 8** o superior
3. **Cuenta de Firebase** (gratuita)
4. **Cuenta de PayPal Developer** (sandbox gratuito)
5. **API Key de ExchangeRate-API** (plan gratuito)

## 🚀 Configuración del Proyecto

### 1. Clonar o Descargar el Proyecto

```bash
cd GameZoneStore
```

### 2. Configurar Firebase

1. Ve a [Firebase Console](https://console.firebase.google.com/)
2. Crea un nuevo proyecto o usa uno existente
3. Agrega una aplicación Android con el package name: `com.gamezone.store`
4. Descarga el archivo `google-services.json`
5. Coloca `google-services.json` en la carpeta `app/`

#### Habilitar servicios en Firebase:

**Authentication:**
- Ve a Authentication > Sign-in method
- Habilita "Email/Password"

**Firestore Database:**
- Ve a Firestore Database
- Crea una base de datos en modo "test" (o producción con reglas)
- Las colecciones se crearán automáticamente al usar la app

**Reglas de Firestore recomendadas (para desarrollo):**

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /usuarios/{userId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null && request.auth.uid == userId;
    }
    
    match /productos/{productId} {
      allow read: if true;
      allow write: if request.auth != null;
    }
    
    match /carrito/{cartId} {
      allow read, write: if request.auth != null && 
                          resource.data.userId == request.auth.uid;
    }
    
    match /pedidos/{orderId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null;
    }
    
    match /pagos/{paymentId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null;
    }
  }
}
```

### 3. Configurar PayPal

1. Ve a [PayPal Developer](https://developer.paypal.com/)
2. Crea una cuenta de desarrollador (gratuita)
3. Ve a "My Apps & Credentials"
4. Crea una app en modo Sandbox
5. Copia el **Client ID** del sandbox

**Actualizar en el código:**

Archivo: `app/src/main/java/com/gamezone/store/activities/CheckoutActivity.java`

```java
private static final String PAYPAL_CLIENT_ID = "TU_CLIENT_ID_AQUI";
```

### 4. Configurar API de Tasa de Cambio

1. Ve a [ExchangeRate-API](https://www.exchangerate-api.com/)
2. Regístrate gratis (1,500 requests/mes)
3. Copia tu API Key

**Actualizar en el código:**

Archivo: `app/src/main/java/com/gamezone/store/services/ExchangeRateService.java`

```java
private static final String API_KEY = "TU_API_KEY_AQUI";
```

### 5. Sincronizar Gradle

1. Abre el proyecto en Android Studio
2. Espera a que Gradle sincronice automáticamente
3. Si hay errores, haz clic en "Sync Now"

### 6. Ejecutar la Aplicación

1. Conecta un dispositivo Android o inicia un emulador
2. Haz clic en el botón "Run" (▶️) en Android Studio
3. Selecciona tu dispositivo/emulador

## 👤 Crear Usuario Administrador

Por defecto, los usuarios registrados tienen rol "user". Para crear un administrador:

### Opción 1: Desde Firebase Console

1. Ve a Firestore Database
2. Busca la colección `usuarios`
3. Encuentra tu usuario
4. Edita el campo `role` y cámbialo a `"admin"`

### Opción 2: Desde el código (primera ejecución)

Puedes modificar temporalmente `RegisterActivity.java`:

```java
User newUser = new User(null, fullName, email, phone);
newUser.setRole("admin"); // Agregar esta línea
```

## 📱 Estructura del Proyecto

```
app/src/main/
├── java/com/gamezone/store/
│   ├── activities/          # Pantallas de la app
│   │   ├── auth/           # Login, Register, ForgotPassword
│   │   ├── admin/          # Panel administrador
│   │   └── ...             # Otras activities
│   ├── adapters/           # RecyclerView adapters
│   ├── fragments/          # Fragments (Home, Catalog, Profile)
│   ├── models/             # Modelos de datos
│   ├── services/           # Firebase, API, PayPal
│   └── utils/              # Utilidades y helpers
├── res/
│   ├── layout/             # Archivos XML de UI
│   ├── drawable/           # Iconos y backgrounds
│   ├── values/             # Colors, strings, themes
│   └── menu/               # Menús de navegación
└── AndroidManifest.xml
```

## 🎨 Diseño

- **Tema**: Oscuro estilo gamer
- **Colores principales**:
  - Fondo: `#0A0A0F`
  - Morado neón: `#7C3AED`
  - Azul neón: `#06B6D4`
- **Tipografía**: Sans-serif system fonts
- **Componentes**: Material Design 3

## 🔐 Credenciales de Prueba PayPal Sandbox

Usa estas credenciales en el sandbox de PayPal:

**Comprador:**
- Email: `sb-buyer@personal.example.com`
- Password: `12345678`

(Crea tus propias cuentas sandbox en PayPal Developer)

## 📊 Colecciones de Firestore

### usuarios
```json
{
  "uid": "string",
  "fullName": "string",
  "email": "string",
  "phone": "string",
  "role": "user|admin",
  "photoUrl": "string",
  "createdAt": timestamp,
  "active": boolean
}
```

### productos
```json
{
  "id": "string",
  "name": "string",
  "price": number,
  "description": "string",
  "category": "string",
  "imageUrl": "string",
  "stock": number,
  "available": boolean,
  "featured": boolean,
  "createdAt": timestamp
}
```

### carrito
```json
{
  "id": "string",
  "userId": "string",
  "productId": "string",
  "productName": "string",
  "productImage": "string",
  "category": "string",
  "price": number,
  "quantity": number,
  "addedAt": timestamp
}
```

### pedidos
```json
{
  "id": "string",
  "userId": "string",
  "userEmail": "string",
  "items": array,
  "subtotal": number,
  "tax": number,
  "shipping": number,
  "total": number,
  "status": "string",
  "address": "string",
  "city": "string",
  "zipCode": "string",
  "paymentId": "string",
  "paymentMethod": "string",
  "createdAt": timestamp
}
```

### pagos
```json
{
  "id": "string",
  "orderId": "string",
  "userId": "string",
  "userEmail": "string",
  "amount": number,
  "currency": "string",
  "method": "string",
  "paypalPaymentId": "string",
  "status": "string",
  "createdAt": timestamp
}
```

## 🐛 Solución de Problemas Comunes

### Error: "google-services.json not found"
- Asegúrate de que el archivo esté en `app/google-services.json`
- Sincroniza Gradle nuevamente

### Error de PayPal: "Invalid Client ID"
- Verifica que hayas copiado el Client ID correcto del sandbox
- Asegúrate de estar usando el Client ID del sandbox, no el de producción

### La tasa de cambio no se actualiza
- Verifica tu API Key de ExchangeRate-API
- Revisa que tengas conexión a internet
- La app usa una tasa de respaldo (4000 COP) si falla la API

### Firebase Authentication falla
- Verifica que hayas habilitado "Email/Password" en Firebase Console
- Revisa que el `google-services.json` sea del proyecto correcto

## 📝 Notas Importantes

- **Modo Sandbox**: PayPal está configurado en modo sandbox para pruebas
- **API Gratuita**: ExchangeRate-API tiene límite de 1,500 requests/mes en plan gratuito
- **Imágenes**: Usa URLs de imágenes públicas para los productos
- **Seguridad**: Las reglas de Firestore mostradas son para desarrollo, ajústalas para producción

## 📄 Licencia

Proyecto educativo - Universidad

## 👨‍💻 Autor

Desarrollado como proyecto universitario de aplicaciones móviles.

---

**¿Necesitas ayuda?** Revisa la documentación de:
- [Firebase](https://firebase.google.com/docs)
- [PayPal SDK](https://developer.paypal.com/docs/checkout/mobile/android/)
- [ExchangeRate-API](https://www.exchangerate-api.com/docs)
