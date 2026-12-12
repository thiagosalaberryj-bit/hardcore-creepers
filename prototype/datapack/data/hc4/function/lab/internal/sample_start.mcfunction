scoreboard players set #n hc4.sys 0
scoreboard players set #count0 hc4.sys 0
scoreboard players set #count1 hc4.sys 0
scoreboard players set #count2 hc4.sys 0
scoreboard players set #count3 hc4.sys 0
scoreboard players set #count4 hc4.sys 0
scoreboard players set #count5 hc4.sys 0
scoreboard players set #count6 hc4.sys 0
scoreboard players set #count7 hc4.sys 0
scoreboard players set #count8 hc4.sys 0
scoreboard players set #count9 hc4.sys 0
scoreboard players set #skipped hc4.sys 0
function hc4:lab/internal/sample_loop
tellraw @s {"text":"Muestra aleatoria de 1000 elecciones (sin invocar entidades).","color":"gold"}
tellraw @s [{"text":"Normal: ","color":"gray"},{"score":{"name":"#count0","objective":"hc4.sys"}}]
tellraw @s [{"text":"Acechador: ","color":"yellow"},{"score":{"name":"#count1","objective":"hc4.sys"}}]
tellraw @s [{"text":"Emboscador: ","color":"dark_green"},{"score":{"name":"#count2","objective":"hc4.sys"}}]
tellraw @s [{"text":"Demoledor: ","color":"gold"},{"score":{"name":"#count3","objective":"hc4.sys"}}]
tellraw @s [{"text":"Cazador: ","color":"red"},{"score":{"name":"#count4","objective":"hc4.sys"}}]
tellraw @s [{"text":"Kamikaze: ","color":"dark_red"},{"score":{"name":"#count5","objective":"hc4.sys"}}]
tellraw @s [{"text":"Fantasma: ","color":"aqua"},{"score":{"name":"#count6","objective":"hc4.sys"}}]
tellraw @s [{"text":"Corruptor: ","color":"dark_purple"},{"score":{"name":"#count7","objective":"hc4.sys"}}]
tellraw @s [{"text":"Tempestad: ","color":"blue"},{"score":{"name":"#count8","objective":"hc4.sys"}}]
tellraw @s [{"text":"Flashbang: ","color":"white"},{"score":{"name":"#count9","objective":"hc4.sys"}}]
execute if score #skipped hc4.sys matches 1.. run tellraw @s [{"text":"Sin variante elegible: ","color":"gray"},{"score":{"name":"#skipped","objective":"hc4.sys"}}]
