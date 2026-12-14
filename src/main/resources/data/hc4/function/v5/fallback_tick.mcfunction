scoreboard players operation @s hc5.tick = #tick5 hc4.sys
execute if entity @s[tag=hc5_irreversible] run function hc4:v5/fallback_ignite
execute if entity @s[tag=hc4_tempestad] run function hc4:v5/tempest_tick
