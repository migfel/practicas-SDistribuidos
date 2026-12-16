
from flask import Flask, request, render_template_string
import requests

app = Flask(__name__)

# API KEY DE OPENWEATHER
OPENWEATHER_API_KEY = "TU_API_KEY"

HTML = """
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>GeoMusic</title>
</head>
<body>
    <h1>GeoMusic - Recomendaciones musicales</h1>

    <form method="POST">
        <input type="text" name="ciudad"
               placeholder="Introduce una ciudad" required>
        <button type="submit">Consultar</button>
    </form>

    {% if error %}
        <p style="color:red">{{ error }}</p>
    {% endif %}

    {% if clima %}
        <h2>{{ clima.ciudad }}</h2>
        <p>Temperatura: {{ clima.temperatura }} °C</p>
        <p>Clima: {{ clima.descripcion }}</p>

        <h3>Recomendación musical: {{ genero }}</h3>

        {% for cancion in canciones %}
            <hr>
            <b>{{ cancion.titulo }}</b><br>
            Artista: {{ cancion.artista }}<br>
            Duración: {{ cancion.duracion }}<br>
            <a href="{{ cancion.url }}" target="_blank">
                Consultar en MusicBrainz
            </a>
        {% endfor %}

        {% if not canciones %}
            <p>No se encontraron canciones.</p>
        {% endif %}
    {% endif %}
</body>
</html>
"""


def obtener_clima(ciudad):

    url = "https://api.openweathermap.org/data/2.5/weather"

    parametros = {
        "q": ciudad,
        "appid": OPENWEATHER_API_KEY,
        "units": "metric",
        "lang": "es"
    }

    respuesta = requests.get(url, params=parametros, timeout=15)
    respuesta.raise_for_status()

    datos = respuesta.json()

    return {
        "ciudad": datos["name"],
        "temperatura": datos["main"]["temp"],
        "descripcion": datos["weather"][0]["description"]
    }


def buscar_musica(genero):

    url = "https://musicbrainz.org/ws/2/recording/"

    parametros = {
        "query": f'tag:"{genero}"',
        "fmt": "json",
        "limit": 5
    }

    headers = {
        "User-Agent": "GeoMusicPractica/1.0 (alumno@example.com)"
    }

    respuesta = requests.get(
        url,
        params=parametros,
        headers=headers,
        timeout=20
    )

    respuesta.raise_for_status()
    datos = respuesta.json()

    canciones = []

    for registro in datos.get("recordings", []):

        artistas = registro.get("artist-credit", [])

        artista = "".join(
            elemento.get("name", "")
            if isinstance(elemento, dict)
            else str(elemento)
            for elemento in artistas
        )

        duracion_ms = registro.get("length")

        if duracion_ms:
            segundos = duracion_ms // 1000
            duracion = f"{segundos // 60}:{segundos % 60:02d}"
        else:
            duracion = "No disponible"

        mbid = registro.get("id")

        canciones.append({
            "titulo": registro.get("title", "Sin título"),
            "artista": artista or "No disponible",
            "duracion": duracion,
            "url": f"https://musicbrainz.org/recording/{mbid}"
        })

    return canciones


@app.route("/", methods=["GET", "POST"])
def inicio():

    clima = None
    genero = None
    canciones = []
    error = None

    if request.method == "POST":

        ciudad = request.form.get("ciudad", "").strip()

        try:
            clima = obtener_clima(ciudad)

            if clima["temperatura"] > 20:
                genero = "pop"
            else:
                genero = "rock"

            canciones = buscar_musica(genero)

            print("Ciudad:", clima["ciudad"])
            print("Temperatura:", clima["temperatura"])
            print("Género musical:", genero)
            print("Canciones encontradas:", len(canciones))

        except requests.exceptions.RequestException as e:
            error = f"Error al consultar los servicios: {e}"

    return render_template_string(
        HTML,
        clima=clima,
        genero=genero,
        canciones=canciones,
        error=error
    )


if __name__ == "__main__":
    app.run(debug=True)
