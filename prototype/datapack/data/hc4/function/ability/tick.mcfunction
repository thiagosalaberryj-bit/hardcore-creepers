scoreboard players operation @s hc4.stamp = #epoch hc4.sys
execute if score @s hc4.cd matches 1.. run scoreboard players remove @s hc4.cd 5
execute if score @s hc4.warn matches 1.. run scoreboard players remove @s hc4.warn 5
execute if entity @s[tag=hc4_cazador] if score @s hc4.burst matches 5 run attribute @s minecraft:generic.movement_speed modifier remove hc4:burst
execute if score @s hc4.burst matches 1.. run scoreboard players remove @s hc4.burst 5
execute if entity @s[tag=hc4_acechador] run function hc4:ability/acechador
execute if entity @s[tag=hc4_emboscador] run function hc4:ability/emboscador
execute if entity @s[tag=hc4_demoledor] run function hc4:ability/demoledor
execute if entity @s[tag=hc4_cazador] run function hc4:ability/cazador
execute if entity @s[tag=hc4_kamikaze] run function hc4:ability/kamikaze
execute if entity @s[tag=hc4_fantasma] run function hc4:ability/fantasma
execute if entity @s[tag=hc4_corruptor] run function hc4:ability/corruptor
execute if entity @s[tag=hc4_tempestad] run function hc4:ability/tempestad
