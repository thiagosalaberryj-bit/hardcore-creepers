execute if data entity @s HandItems[].id run function hc4:gear/clear
execute if data entity @s ArmorItems[].id run function hc4:gear/clear
execute if data entity @s {CanPickUpLoot:1b} run data merge entity @s {CanPickUpLoot:0b}
ride @s dismount
execute if entity @s[tag=hc4_managed,tag=!hc4_tempestad,nbt={powered:1b}] run data merge entity @s {powered:0b}
execute if entity @s[tag=hc4_tempestad] unless data entity @s {powered:1b} run data merge entity @s {powered:1b}
