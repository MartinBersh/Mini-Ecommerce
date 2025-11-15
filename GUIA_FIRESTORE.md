# Guía de Integración con Firebase Firestore

Esta guía te ayudará a conectar la aplicación con Firebase Firestore para reemplazar los datos mock con datos reales.

## 📋 Tabla de Contenidos

1. [Configuración Inicial de Firebase](#configuración-inicial-de-firebase)
2. [Estructura de Base de Datos](#estructura-de-base-de-datos)
3. [Implementación en el Código](#implementación-en-el-código)
4. [Pruebas](#pruebas)

---

## 🔧 Configuración Inicial de Firebase

### Paso 1: Crear Proyecto en Firebase Console

1. Ve a [Firebase Console](https://console.firebase.google.com/)
2. Haz clic en "Agregar proyecto" o selecciona un proyecto existente
3. Completa el nombre del proyecto y sigue las instrucciones
4. Desactiva Google Analytics si no lo necesitas (opcional)

### Paso 2: Registrar la Aplicación Android

1. En Firebase Console, haz clic en el ícono de Android
2. Ingresa el **Package name**: `com.example.ecommerce`
   - Puedes encontrarlo en `app/build.gradle.kts` en `applicationId`
3. Descarga el archivo `google-services.json`
4. Coloca el archivo en: `app/google-services.json`

### Paso 3: Agregar Dependencias de Firebase

Abre `app/build.gradle.kts` y agrega las siguientes dependencias:

```kotlin
plugins {
    // ... plugins existentes
    id("com.google.gms.google-services") version "4.4.2" apply false
}

// En la sección dependencies, agrega:
dependencies {
    // ... dependencias existentes
    
    // Firebase BOM (Bill of Materials)
    implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
    
    // Firestore
    implementation("com.google.firebase:firebase-firestore-ktx")
    
    // Coroutines para await() (si no está ya incluido)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.7.3")
}
```

### Paso 4: Agregar Plugin en build.gradle.kts del Proyecto

Abre `build.gradle.kts` (nivel raíz) y agrega:

```kotlin
buildscript {
    dependencies {
        classpath("com.google.gms:google-services:4.4.2")
    }
}
```

Luego, en `app/build.gradle.kts`, al inicio del archivo:

```kotlin
plugins {
    // ... otros plugins
    id("com.google.gms.google-services")
}
```

### Paso 5: Sincronizar el Proyecto

1. Haz clic en "Sync Now" en Android Studio
2. Espera a que se descarguen todas las dependencias

---

## 🗄️ Estructura de Base de Datos

### Colección: `users`

Crea una colección llamada **`users`** en Firestore con la siguiente estructura:

**Documento ID**: Puede ser el username o un ID generado automáticamente

**Campos del documento**:
```json
{
  "username": "admin",
  "password": "admin123"
}
```

**Ejemplos de documentos**:
- `users/admin` → `{ "username": "admin", "password": "admin123" }`
- `users/usuario` → `{ "username": "usuario", "password": "password123" }`
- `users/test` → `{ "username": "test", "password": "test123" }`

**⚠️ IMPORTANTE**: En producción, **NUNCA** almacenes contraseñas en texto plano. Usa Firebase Authentication o hashea las contraseñas con algoritmos seguros (bcrypt, Argon2, etc.).

### Colección: `products`

Crea una colección llamada **`products`** en Firestore con la siguiente estructura:

**Documento ID**: ID generado automáticamente por Firestore

**Campos del documento**:
```json
{
  "name": "Laptop Gaming",
  "price": 1299.99,
  "description": "Laptop de alto rendimiento para gaming...",
  "imageUrl": "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=400"
}
```

**Ejemplos de documentos**:
```json
{
  "name": "Laptop Gaming",
  "price": 1299.99,
  "description": "Laptop de alto rendimiento para gaming con procesador Intel i7, 16GB RAM, SSD 512GB y tarjeta gráfica RTX 4060.",
  "imageUrl": "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=400"
}
```

```json
{
  "name": "Smartphone Pro",
  "price": 899.99,
  "description": "Smartphone con pantalla AMOLED de 6.7 pulgadas, cámara de 108MP...",
  "imageUrl": "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=400"
}
```

### Cómo Crear las Colecciones en Firestore

1. Ve a Firebase Console → Firestore Database
2. Haz clic en "Crear base de datos"
3. Selecciona modo de prueba (para desarrollo) o modo de producción
4. Elige una ubicación para tu base de datos
5. Una vez creada, haz clic en "Iniciar colección"
6. Nombre de colección: `users`
7. Agrega documentos manualmente o importa desde JSON

---

## 💻 Implementación en el Código

### Paso 1: Actualizar AuthRepository.kt

Abre `app/src/main/java/com/example/ecommerce/data/repository/AuthRepository.kt` y reemplaza la función `validateUser()`:

```kotlin
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

suspend fun validateUser(username: String, password: String): Result<String> {
    return try {
        val db = FirebaseFirestore.getInstance()
        val query = db.collection("users")
            .whereEqualTo("username", username)
            .limit(1)
            .get()
            .await()
        
        if (query.documents.isEmpty()) {
            Result.failure(Exception("Usuario no encontrado"))
        } else {
            val userDoc = query.documents[0]
            val storedPassword = userDoc.getString("password") ?: ""
            
            // Comparar password (en producción usar hash)
            if (storedPassword == password) {
                Result.success(username)
            } else {
                Result.failure(Exception("Contraseña incorrecta"))
            }
        }
    } catch (e: Exception) {
        Result.failure(e)
    }
}
```

### Paso 2: Actualizar ProductRepository.kt

Abre `app/src/main/java/com/example/ecommerce/data/repository/ProductRepository.kt` y reemplaza la función `getAllProducts()`:

```kotlin
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

suspend fun getAllProducts(): List<Product> {
    return try {
        val db = FirebaseFirestore.getInstance()
        val snapshot = db.collection("products")
            .get()
            .await()
        
        snapshot.documents.map { doc ->
            Product(
                id = doc.id,
                name = doc.getString("name") ?: "",
                price = doc.getDouble("price") ?: 0.0,
                description = doc.getString("description") ?: "",
                imageUrl = doc.getString("imageUrl") ?: ""
            )
        }
    } catch (e: Exception) {
        emptyList() // O manejar el error según tu lógica
    }
}
```

### Paso 3: Verificar Imports

Asegúrate de tener estos imports en los repositorios:

```kotlin
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
```

---

## 🧪 Pruebas

### Probar Autenticación

1. Asegúrate de tener al menos un usuario en la colección `users`
2. Ejecuta la aplicación
3. Intenta iniciar sesión con las credenciales de Firestore
4. Verifica que navegue correctamente a la pantalla de catálogo

### Probar Catálogo

1. Asegúrate de tener al menos un producto en la colección `products`
2. Inicia sesión en la aplicación
3. Verifica que los productos se muestren correctamente
4. Verifica que las imágenes se carguen desde las URLs

### Solución de Problemas

**Error: "Missing google-services.json"**
- Verifica que el archivo `google-services.json` esté en `app/google-services.json`
- Sincroniza el proyecto nuevamente

**Error: "Collection not found"**
- Verifica que las colecciones `users` y `products` existan en Firestore
- Verifica que los nombres de las colecciones sean exactamente `users` y `products` (case-sensitive)

**Error: "Permission denied"**
- Ve a Firestore Database → Reglas
- Para desarrollo, puedes usar reglas temporales:
  ```
  rules_version = '2';
  service cloud.firestore {
    match /databases/{database}/documents {
      match /{document=**} {
        allow read, write: if true;
      }
    }
  }
  ```
  ⚠️ **NO uses estas reglas en producción**. Configura reglas de seguridad apropiadas.

**Los productos no se cargan**
- Verifica la consola de Android Studio para ver errores
- Verifica que los campos en Firestore coincidan con los nombres en el código (`name`, `price`, `description`, `imageUrl`)
- Verifica que los tipos de datos sean correctos (price debe ser number, no string)

---

## 📝 Notas Importantes

1. **Seguridad**: Las reglas de Firestore mostradas arriba son solo para desarrollo. Configura reglas de seguridad apropiadas para producción.

2. **Contraseñas**: En producción, usa Firebase Authentication en lugar de almacenar contraseñas en Firestore.

3. **Índices**: Si planeas hacer consultas más complejas, es posible que necesites crear índices en Firestore.

4. **Offline**: Firestore tiene soporte offline por defecto. Los datos se sincronizarán automáticamente cuando haya conexión.

---

## ✅ Checklist Final

- [ ] Proyecto creado en Firebase Console
- [ ] Aplicación Android registrada en Firebase
- [ ] Archivo `google-services.json` agregado al proyecto
- [ ] Dependencias de Firebase agregadas en `build.gradle.kts`
- [ ] Plugin de Google Services agregado
- [ ] Colección `users` creada en Firestore
- [ ] Colección `products` creada en Firestore
- [ ] Código actualizado en `AuthRepository.kt`
- [ ] Código actualizado en `ProductRepository.kt`
- [ ] Proyecto sincronizado
- [ ] Aplicación probada y funcionando

---

¡Listo! Tu aplicación ahora está conectada con Firebase Firestore. 🎉

