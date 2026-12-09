# Apuntes
en la terminal.
abrimos en la terminal y vemos la carpeta del compose: en este caso la carpeta mysql 
comprobamos si el docker esta encendido: 'docker compose ps'

encendemos y comprobamos `docker compose up -d --
docker compose ps` 

para cargar la base de datos copiamos el archivo en el compose misma altura.  lo cargamos con el root
`docker compose exec -T mysql mysql -uroot -pTU_CLAVE_ROOT < 01_jugueteria.sql`

volvemos a entrar ala bd. con el usuario y contraseña ad_pass
`docker compose exec mysql mysql -uad_user -p navidad_modelo_01`
comprobamos la consulta " SELECT COUNT(*) FROM producto;" ejemplo. 

para comprobar el codigo es usando el `mvn compile`


mvn clean compile exec:java -Dexec.mainClass=es.curso.ad.consumidor.Main