tag @s remove hc4_measuring
execute store result score @s hc4.after run data get entity @s Health 10
tellraw @s [{"text":"Medicion (unidades de 0,1 HP; 20 unidades = 1 corazon): inicial "},{"score":{"name":"@s","objective":"hc4.before"}},{"text":" | final "},{"score":{"name":"@s","objective":"hc4.after"}},{"text":" | estadistica dano recibido "},{"score":{"name":"@s","objective":"hc4.damage"}},{"text":" | muertes "},{"score":{"name":"@s","objective":"hc4.deaths"}}]
tellraw @s {"text":"La estadistica puede incluir otros danos; para una medicion exacta compara salud antes y despues sin regeneracion.","color":"gray"}
