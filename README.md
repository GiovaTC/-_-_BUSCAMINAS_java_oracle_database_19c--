# -_-_BUSCAMINAS_java_oracle_database_19c--
# 💣 BUSCAMINAS – Java + Oracle Database 19c:

<img width="1254" height="1254" alt="image" src="https://github.com/user-attachments/assets/53340b20-d76a-46bf-ac8a-f6a608351f8b" />

```

## 1. Descripción del proyecto
Aplicación de consola desarrollada en Java 21 utilizando IntelliJ IDEA y Oracle Database 19c.
El proyecto implementa el clásico juego BUSCAMINAS, donde el jugador debe descubrir las casillas 
de un tablero sin encontrar las minas escondidas. La aplicación almacena en Oracle 19c la 
información de los jugadores, partidas y movimientos realizados .

## 2. Tecnologías utilizadas

| Tecnología | Versión |
|---|---|
| Java JDK | 21 |
| IntelliJ IDEA | 2026 |
| Oracle Database | 19c |
| JDBC | Oracle JDBC |
| Maven | 3.x |
| ojdbc11 | 23.6.0.24.10 |

## 3. Funcionalidades

- Registro del nombre del jugador.
- Generación aleatoria del tablero.
- Tablero de 9 filas por 9 columnas.
- Distribución aleatoria de 10 minas.
- Detección de minas cercanas.
- Validación de filas y columnas.
- Detección de partidas ganadas y perdidas.
- Registro de partidas en Oracle 19c.
- Registro de movimientos individuales.
- Consulta del historial de partidas.
- Consulta de estadísticas de jugadores.

## 4. Estructura del proyecto

```text
BuscaminasOracle/
│
├── pom.xml
├── README.md
├── .gitignore
│
├── sql/
│   └── buscaminas.sql
│
└── src/
    └── main/
        └── java/
            └── com/
                └── buscaminas/
                    │
                    ├── Main.java
                    ├── ConexionOracle.java
                    ├── Tablero.java
                    ├── PartidaDAO.java
                    └── MovimientoDAO.java
```

## 5. Configuración de Oracle Database 19c

### 5.1. Crear las tablas

Crear el archivo:

`sql/buscaminas.sql`

```sql
-- =========================================
-- PROYECTO BUSCAMINAS
-- ORACLE DATABASE 19C
-- =========================================

CREATE TABLE PARTIDA_BUSCAMINAS (
    ID_PARTIDA NUMBER PRIMARY KEY,
    JUGADOR VARCHAR2(100) NOT NULL,
    FECHA_INICIO TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FECHA_FIN TIMESTAMP,
    ESTADO VARCHAR2(20) DEFAULT 'EN_CURSO',
    MOVIMIENTOS NUMBER DEFAULT 0,
    MINAS NUMBER DEFAULT 10
);

CREATE TABLE MOVIMIENTO_BUSCAMINAS (
    ID_MOVIMIENTO NUMBER PRIMARY KEY,
    ID_PARTIDA NUMBER NOT NULL,
    FILA NUMBER NOT NULL,
    COLUMNA NUMBER NOT NULL,
    RESULTADO VARCHAR2(20),
    FECHA_MOVIMIENTO TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT FK_MOV_PARTIDA
    FOREIGN KEY (ID_PARTIDA)
    REFERENCES PARTIDA_BUSCAMINAS(ID_PARTIDA)
);

-- SECUENCIA DE PARTIDAS

CREATE SEQUENCE SEQ_PARTIDA
START WITH 1
INCREMENT BY 1;

-- SECUENCIA DE MOVIMIENTOS

CREATE SEQUENCE SEQ_MOVIMIENTO
START WITH 1
INCREMENT BY 1;

-- CONSULTAR PARTIDAS

SELECT *
FROM PARTIDA_BUSCAMINAS
ORDER BY ID_PARTIDA DESC;

-- CONSULTAR MOVIMIENTOS

SELECT *
FROM MOVIMIENTO_BUSCAMINAS
ORDER BY ID_MOVIMIENTO DESC;

-- CONSULTAR PARTIDAS Y MOVIMIENTOS

SELECT
    P.ID_PARTIDA,
    P.JUGADOR,
    P.ESTADO,
    P.MOVIMIENTOS,
    M.FILA,
    M.COLUMNA,
    M.RESULTADO
FROM PARTIDA_BUSCAMINAS P
LEFT JOIN MOVIMIENTO_BUSCAMINAS M
ON P.ID_PARTIDA = M.ID_PARTIDA
ORDER BY P.ID_PARTIDA, M.ID_MOVIMIENTO;
```

### 5.2. Configuración de conexión

Valores de conexión utilizados:

```text
HOST: localhost
PUERTO: 1521
SERVICE NAME: orcl
BASE DE DATOS: Oracle 19c
```

Ejecutar el script desde Oracle SQL Developer, conectado al esquema que utilizará la aplicación.

## 6. Configuración Maven

Crear el archivo `pom.xml` en la raíz del proyecto.

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         https://maven.apache.org/xsd/maven-4.0.0.xsd">

    <modelVersion>4.0.0</modelVersion>

    <groupId>com.buscaminas</groupId>
    <artifactId>BuscaminasOracle</artifactId>
    <version>1.0-SNAPSHOT</version>

    <properties>
        <maven.compiler.source>21</maven.compiler.source>
        <maven.compiler.target>21</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>

        <dependency>
            <groupId>com.oracle.database.jdbc</groupId>
            <artifactId>ojdbc11</artifactId>
            <version>23.6.0.24.10</version>
        </dependency>

    </dependencies>

</project>
```

IntelliJ IDEA descargará automáticamente el controlador JDBC.

## 7. Código fuente Java completo

Todos los archivos Java deben ubicarse dentro del paquete:

`com.buscaminas`

### 7.1. ConexionOracle.java

Clase encargada de establecer la conexión con Oracle Database 19c.

```java
package com.buscaminas;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionOracle {

    private static final String URL =
            "jdbc:oracle:thin:@localhost:1521/orcl";

    private static final String USUARIO = "SYSTEM";

    private static final String PASSWORD = "TU_PASSWORD";

    public static Connection conectar() throws SQLException {

        return DriverManager.getConnection(
                URL,
                USUARIO,
                PASSWORD
        );
    }
}
```

**Importante:** reemplazar `SYSTEM` y `TU_PASSWORD` por las credenciales del usuario Oracle que contiene las tablas del proyecto. Se recomienda utilizar un esquema propio en lugar de SYSTEM.

### 7.2. Tablero.java

Clase encargada de generar el tablero, distribuir las minas y calcular las minas cercanas.

```java
package com.buscaminas;

import java.util.Random;

public class Tablero {

    private final int TAMANO = 9;

    private final int TOTAL_MINAS = 10;

    private final int[][] tablero =
            new int[TAMANO][TAMANO];

    private final boolean[][] visible =
            new boolean[TAMANO][TAMANO];

    public Tablero() {

        generarMinas();

        calcularNumeros();
    }

    private void generarMinas() {

        Random random = new Random();

        int minas = 0;

        while (minas < TOTAL_MINAS) {

            int fila = random.nextInt(TAMANO);

            int columna = random.nextInt(TAMANO);

            if (tablero[fila][columna] != -1) {

                tablero[fila][columna] = -1;

                minas++;
            }
        }
    }

    private void calcularNumeros() {

        for (int f = 0; f < TAMANO; f++) {

            for (int c = 0; c < TAMANO; c++) {

                if (tablero[f][c] == -1) {
                    continue;
                }

                int contador = 0;

                for (int i = -1; i <= 1; i++) {

                    for (int j = -1; j <= 1; j++) {

                        int nf = f + i;

                        int nc = c + j;

                        if (nf >= 0 && nf < TAMANO &&
                            nc >= 0 && nc < TAMANO &&
                            tablero[nf][nc] == -1) {

                            contador++;
                        }
                    }
                }

                tablero[f][c] = contador;
            }
        }
    }

    public int revelar(int fila, int columna) {

        visible[fila][columna] = true;

        return tablero[fila][columna];
    }

    public boolean estaVisible(int fila, int columna) {

        return visible[fila][columna];
    }

    public boolean todasLasSegurasEstanVisibles() {

        for (int f = 0; f < TAMANO; f++) {

            for (int c = 0; c < TAMANO; c++) {

                if (tablero[f][c] != -1 &&
                    !visible[f][c]) {

                    return false;
                }
            }
        }

        return true;
    }

    public void mostrarTablero(boolean mostrarMinas) {

        System.out.println();

        System.out.print("    ");

        for (int c = 0; c < TAMANO; c++) {

            System.out.print(c + " ");
        }

        System.out.println();

        for (int f = 0; f < TAMANO; f++) {

            System.out.printf("%2d  ", f);

            for (int c = 0; c < TAMANO; c++) {

                if (visible[f][c] || mostrarMinas) {

                    if (tablero[f][c] == -1) {

                        System.out.print("* ");

                    } else {

                        System.out.print(
                                tablero[f][c] + " "
                        );
                    }

                } else {

                    System.out.print("# ");
                }
            }

            System.out.println();
        }

        System.out.println();
    }

    public int getTotalMinas() {

        return TOTAL_MINAS;
    }
}
```

### 7.3. PartidaDAO.java

Clase DAO encargada de registrar las partidas, actualizar sus resultados y consultar el historial.

```java
package com.buscaminas;

import java.sql.*;

public class PartidaDAO {

    public int crearPartida(
            String jugador,
            int minas
    ) throws SQLException {

        String sql = """
                INSERT INTO PARTIDA_BUSCAMINAS
                (ID_PARTIDA, JUGADOR, ESTADO, MOVIMIENTOS, MINAS)
                VALUES (SEQ_PARTIDA.NEXTVAL, ?, 'EN_CURSO', 0, ?)
                """;

        try (Connection con = ConexionOracle.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, jugador);

            ps.setInt(2, minas);

            ps.executeUpdate();

            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(
                         "SELECT SEQ_PARTIDA.CURRVAL FROM DUAL")) {

                if (rs.next()) {

                    return rs.getInt(1);
                }
            }
        }

        throw new SQLException(
                "No se pudo crear la partida."
        );
    }

    public void finalizarPartida(
            int idPartida,
            String estado,
            int movimientos
    ) throws SQLException {

        String sql = """
                UPDATE PARTIDA_BUSCAMINAS
                SET ESTADO = ?,
                    MOVIMIENTOS = ?,
                    FECHA_FIN = CURRENT_TIMESTAMP
                WHERE ID_PARTIDA = ?
                """;

        try (Connection con = ConexionOracle.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, estado);

            ps.setInt(2, movimientos);

            ps.setInt(3, idPartida);

            ps.executeUpdate();
        }
    }

    public void consultarHistorial() throws SQLException {

        String sql = """
                SELECT ID_PARTIDA,
                       JUGADOR,
                       FECHA_INICIO,
                       ESTADO,
                       MOVIMIENTOS
                FROM PARTIDA_BUSCAMINAS
                ORDER BY ID_PARTIDA DESC
                """;

        try (Connection con = ConexionOracle.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println(
                    "\n===== HISTORIAL DE PARTIDAS ====="
            );

            while (rs.next()) {

                System.out.println("-----------------------------");

                System.out.println(
                        "Partida: " +
                        rs.getInt("ID_PARTIDA")
                );

                System.out.println(
                        "Jugador: " +
                        rs.getString("JUGADOR")
                );

                System.out.println(
                        "Fecha: " +
                        rs.getTimestamp("FECHA_INICIO")
                );

                System.out.println(
                        "Estado: " +
                        rs.getString("ESTADO")
                );

                System.out.println(
                        "Movimientos: " +
                        rs.getInt("MOVIMIENTOS")
                );
            }
        }
    }
}
```

### 7.4. MovimientoDAO.java

Clase DAO encargada de almacenar los movimientos realizados durante cada partida.

```java
package com.buscaminas;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class MovimientoDAO {

    public void registrarMovimiento(
            int idPartida,
            int fila,
            int columna,
            String resultado
    ) throws SQLException {

        String sql = """
                INSERT INTO MOVIMIENTO_BUSCAMINAS
                (ID_MOVIMIENTO, ID_PARTIDA,
                 FILA, COLUMNA, RESULTADO)
                VALUES
                (SEQ_MOVIMIENTO.NEXTVAL, ?, ?, ?, ?)
                """;

        try (Connection con = ConexionOracle.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idPartida);

            ps.setInt(2, fila);

            ps.setInt(3, columna);

            ps.setString(4, resultado);

            ps.executeUpdate();
        }
    }
}
```

### 7.5. Main.java

Clase principal que contiene el menú, controla el desarrollo de las partidas y permite consultar el historial.

```java
package com.buscaminas;

import java.sql.SQLException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        PartidaDAO partidaDAO = new PartidaDAO();

        MovimientoDAO movimientoDAO = new MovimientoDAO();

        System.out.println("================================");

        System.out.println("       JUEGO BUSCAMINAS");

        System.out.println("       JAVA + ORACLE 19C");

        System.out.println("================================");

        while (true) {

            System.out.println("\n1. Nueva partida");

            System.out.println("2. Consultar historial");

            System.out.println("3. Salir");

            System.out.print("Seleccione una opcion: ");

            int opcion = leerEntero(scanner);

            try {

                switch (opcion) {

                    case 1:

                        jugar(
                                scanner,
                                partidaDAO,
                                movimientoDAO
                        );

                        break;

                    case 2:

                        partidaDAO.consultarHistorial();

                        break;

                    case 3:

                        System.out.println(
                                "Gracias por jugar."
                        );

                        return;

                    default:

                        System.out.println(
                                "Opcion incorrecta."
                        );
                }

            } catch (SQLException e) {

                System.out.println(
                        "Error de Oracle: " +
                        e.getMessage()
                );
            }
        }
    }

    private static void jugar(
            Scanner scanner,
            PartidaDAO partidaDAO,
            MovimientoDAO movimientoDAO
    ) throws SQLException {

        System.out.print("\nNombre del jugador: ");

        String jugador = scanner.nextLine().trim();

        if (jugador.isEmpty() || jugador.length() > 100) {

            System.out.println("Nombre invalido.");

            return;
        }

        Tablero tablero = new Tablero();

        int movimientos = 0;

        String estado = "EN_CURSO";

        int idPartida = partidaDAO.crearPartida(
                jugador,
                tablero.getTotalMinas()
        );

        System.out.println("\nPartida registrada.");

        System.out.println(
                "ID de partida: " + idPartida
        );

        System.out.println(
                "\nEncuentra todas las casillas libres."
        );

        System.out.println(
                "Hay 10 minas escondidas."
        );

        System.out.println(
                "Filas y columnas: 0 a 8."
        );

        System.out.println(
                "Simbolo # = Casilla oculta."
        );

        System.out.println(
                "Simbolo * = Mina."
        );

        boolean terminar = false;

        while (!terminar) {

            tablero.mostrarTablero(false);

            System.out.print("Ingrese fila: ");

            int fila = leerEntero(scanner);

            System.out.print("Ingrese columna: ");

            int columna = leerEntero(scanner);

            if (fila < 0 || fila > 8 ||
                columna < 0 || columna > 8) {

                System.out.println(
                        "Coordenadas fuera del tablero."
                );

                continue;
            }

            if (tablero.estaVisible(fila, columna)) {

                System.out.println(
                        "Esta casilla ya fue descubierta."
                );

                continue;
            }

            int resultado = tablero.revelar(
                    fila,
                    columna
            );

            movimientos++;

            String tipoMovimiento;

            if (resultado == -1) {

                tipoMovimiento = "MINA";

                estado = "PERDIDA";

                terminar = true;

                System.out.println(
                        "\n¡BOOM! Encontraste una mina."
                );

                System.out.println("HAS PERDIDO.");

            } else {

                tipoMovimiento = "SEGURA";

                System.out.println(
                        "Casilla segura. Minas cercanas: " +
                        resultado
                );

                if (tablero.todasLasSegurasEstanVisibles()) {

                    estado = "GANADA";

                    terminar = true;

                    System.out.println(
                            "\n¡FELICITACIONES!"
                    );

                    System.out.println("HAS GANADO.");
                }
            }

            movimientoDAO.registrarMovimiento(
                    idPartida,
                    fila,
                    columna,
                    tipoMovimiento
            );
        }

        tablero.mostrarTablero(true);

        partidaDAO.finalizarPartida(
                idPartida,
                estado,
                movimientos
        );

        System.out.println(
                "================================"
        );

        System.out.println(
                "RESULTADO DE LA PARTIDA"
        );

        System.out.println("Jugador: " + jugador);

        System.out.println("ID: " + idPartida);

        System.out.println("Estado: " + estado);

        System.out.println(
                "Movimientos: " + movimientos
        );

        System.out.println(
                "Informacion guardada en Oracle 19c."
        );

        System.out.println(
                "================================"
        );
    }

    private static int leerEntero(Scanner scanner) {

        while (!scanner.hasNextInt()) {

            System.out.print(
                    "Ingrese un numero valido: "
            );

            scanner.next();
        }

        int numero = scanner.nextInt();

        scanner.nextLine();

        return numero;
    }
}
```

## 8. Archivo .gitignore

Crear `.gitignore` en la raíz del proyecto.

```gitignore
# IntelliJ IDEA
.idea/
*.iml
out/

# Maven
target/

# Java
*.class

# Logs
*.log

# Configuración local
.env
application-local.properties
```

## 9. Configuración en IntelliJ IDEA

### Paso 1. Crear proyecto

1. Abrir IntelliJ IDEA.
2. Seleccionar New Project.
3. Nombre: `BuscaminasOracle`.
4. Lenguaje: Java.
5. Build System: Maven.
6. JDK: Java 21.
7. Crear proyecto.

### Paso 2. Crear paquetes

En `src/main/java`, crear el paquete:

`com.buscaminas`

Dentro del paquete crear las siguientes clases:

- Main.java
- ConexionOracle.java
- Tablero.java
- PartidaDAO.java
- MovimientoDAO.java

### Paso 3. Configurar Maven

Copiar el contenido del `pom.xml`.

Actualizar las dependencias desde IntelliJ IDEA.

### Paso 4. Configurar Oracle

1. Iniciar Oracle Database 19c.
2. Abrir Oracle SQL Developer.
3. Conectarse al esquema correspondiente.
4. Ejecutar `buscaminas.sql`.
5. Configurar las credenciales en `ConexionOracle.java`.

### Paso 5. Ejecutar

Abrir `Main.java`.

Seleccionar:

**Run Main.main()**

## 10. Ejemplo de ejecución

```text
================================
       JUEGO BUSCAMINAS
       JAVA + ORACLE 19C
================================

1. Nueva partida
2. Consultar historial
3. Salir

Seleccione una opcion: 1

Nombre del jugador: Giovanny

Partida registrada.
ID de partida: 1

Encuentra todas las casillas libres.
Hay 10 minas escondidas.

Ingrese fila: 3
Ingrese columna: 4

Casilla segura. Minas cercanas: 2

================================
RESULTADO DE LA PARTIDA

Jugador: Giovanny
ID: 1
Estado: GANADA
Movimientos: 71

Informacion guardada en Oracle 19c.
================================
```

*Los resultados son ilustrativos. Cada partida genera un tablero aleatorio.*

## 11. Consultas SQL de verificación

### Consultar partidas

```sql
SELECT
    ID_PARTIDA,
    JUGADOR,
    ESTADO,
    MOVIMIENTOS,
    MINAS,
    FECHA_INICIO,
    FECHA_FIN
FROM PARTIDA_BUSCAMINAS
ORDER BY ID_PARTIDA DESC;
```

### Consultar movimientos

```sql
SELECT
    ID_MOVIMIENTO,
    ID_PARTIDA,
    FILA,
    COLUMNA,
    RESULTADO,
    FECHA_MOVIMIENTO
FROM MOVIMIENTO_BUSCAMINAS
ORDER BY ID_MOVIMIENTO;
```

### Consultar estadísticas

```sql
SELECT
    JUGADOR,
    COUNT(*) AS TOTAL_PARTIDAS,

    SUM(
        CASE
            WHEN ESTADO = 'GANADA' THEN 1
            ELSE 0
        END
    ) AS PARTIDAS_GANADAS,

    SUM(
        CASE
            WHEN ESTADO = 'PERDIDA' THEN 1
            ELSE 0
        END
    ) AS PARTIDAS_PERDIDAS

FROM PARTIDA_BUSCAMINAS

GROUP BY JUGADOR

ORDER BY PARTIDAS_GANADAS DESC;
```

## 12. Arquitectura del proyecto

```text
             JUGADOR
                |
                v
          MAIN.JAVA
                |
                v
           TABLERO.JAVA
                |
                v
          PARTIDADAO.JAVA
                |
                v
         MOVIMIENTODAO.JAVA
                |
                v
         CONEXIONORACLE.JAVA
                |
                v
        ORACLE DATABASE 19C
                |
         -----------------
         |               |
         v               v
   PARTIDAS          MOVIMIENTOS
```

## 13. Resultado esperado

Al finalizar el proyecto tendremos una aplicación de consola desarrollada en Java 21, conectada a Oracle Database 19c mediante JDBC.

El sistema permitirá jugar BUSCAMINAS, registrar las partidas, almacenar los movimientos y consultar los resultados históricos de los jugadores.

**Proyecto:** BUSCAMINAS

**Lenguaje:** Java 21

**IDE:** IntelliJ IDEA

**Base de datos:** Oracle Database 19c

**Conectividad:** JDBC

**Autor:** Proyecto académico y de práctica de desarrollo de software .
:. . / .  
