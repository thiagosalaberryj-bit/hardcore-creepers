scoreboard objectives add hc4.before dummy
scoreboard objectives add hc4.after dummy
scoreboard objectives add hc4.dead0 dummy
scoreboard objectives add hc4.damage minecraft.custom:minecraft.damage_taken
scoreboard objectives add hc4.deaths deathCount
execute unless score #distance hc4.sys matches 2..25 run scoreboard players set #distance hc4.sys 10
