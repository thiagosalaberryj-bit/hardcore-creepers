scoreboard objectives add hc4.sys dummy
scoreboard objectives add hc4.cd dummy
scoreboard objectives add hc4.warn dummy
scoreboard objectives add hc4.burst dummy
scoreboard objectives add hc4.phase dummy
scoreboard objectives add hc4.stamp dummy
scoreboard objectives add hc4.before dummy
scoreboard objectives add hc4.after dummy
scoreboard objectives add hc4.dead0 dummy
scoreboard objectives add hc4.damage minecraft.custom:minecraft.damage_taken
scoreboard objectives add hc4.deaths deathCount
execute unless score #enabled hc4.sys matches 0..1 run scoreboard players set #enabled hc4.sys 1
execute unless score #override hc4.sys matches -1..500 run scoreboard players set #override hc4.sys -1
execute unless score #lab hc4.sys matches 0..1 run scoreboard players set #lab hc4.sys 0
execute unless score #distance hc4.sys matches 2..25 run scoreboard players set #distance hc4.sys 10
execute unless score #d hc4.sys matches 0..250 run scoreboard players set #d hc4.sys 0
scoreboard players operation #appearance_d hc4.sys = #d hc4.sys
scoreboard players set #stat_cap hc4.sys 250
scoreboard players set #clock hc4.sys 0
scoreboard players add #epoch hc4.sys 1
scoreboard players set #full hc4.sys 10000
team add hc4_acechador
team modify hc4_acechador color yellow
team add hc4_emboscador
team modify hc4_emboscador color dark_green
team add hc4_demoledor
team modify hc4_demoledor color gold
team add hc4_cazador
team modify hc4_cazador color red
team add hc4_kamikaze
team modify hc4_kamikaze color dark_red
team add hc4_fantasma
team modify hc4_fantasma color aqua
team add hc4_corruptor
team modify hc4_corruptor color dark_purple
team add hc4_tempestad
team modify hc4_tempestad color blue
team add hc4_flashbang
team add hc4_singularidad
team modify hc4_flashbang color white
team modify hc4_singularidad color light_purple
tellraw @a {"translate":"hc5core.lab.loaded","color":"gold"}

scoreboard objectives add hc5.base dummy
scoreboard objectives add hc5.profile dummy
scoreboard objectives add hc5.heart dummy
scoreboard objectives add hc5.fuse dummy
scoreboard objectives add hc5.sound dummy
scoreboard objectives add hc5.trail dummy
execute unless score #damage_scale hc4.sys matches 0..1 run scoreboard players set #damage_scale hc4.sys 0
scoreboard players set #core hc4.sys 0
scoreboard players set #1000 hc4.sys 1000
scoreboard players set #15 hc4.sys 15
scoreboard players set #60 hc4.sys 60
scoreboard players set #75 hc4.sys 75
scoreboard players set #100 hc4.sys 100
scoreboard players set #150 hc4.sys 150
scoreboard players set #200 hc4.sys 200
function hc4:v5/scale_factor

scoreboard objectives add hc5.tick dummy
scoreboard players set #tick5 hc4.sys 0
