function hc4:prob/draw
execute if score #chosen hc4.sys matches 1 run function hc4:variant/try_special with storage hc4:variant_profiles values.acechador
execute if score #chosen hc4.sys matches 2 run function hc4:variant/try_special with storage hc4:variant_profiles values.emboscador
execute if score #chosen hc4.sys matches 3 run function hc4:variant/try_special with storage hc4:variant_profiles values.demoledor
execute if score #chosen hc4.sys matches 4 run function hc4:variant/try_special with storage hc4:variant_profiles values.cazador
execute if score #chosen hc4.sys matches 5 run function hc4:variant/try_special with storage hc4:variant_profiles values.kamikaze
execute if score #chosen hc4.sys matches 6 run function hc4:variant/try_special with storage hc4:variant_profiles values.fantasma
execute if score #chosen hc4.sys matches 7 run function hc4:variant/try_special with storage hc4:variant_profiles values.corruptor
execute if score #chosen hc4.sys matches 8 run function hc4:variant/try_special with storage hc4:variant_profiles values.tempestad
execute if score #chosen hc4.sys matches 9 run function hc4:variant/try_special with storage hc4:variant_profiles values.flashbang
execute if score #chosen hc4.sys matches 10 run function hc4:variant/try_special with storage hc4:variant_profiles values.singularidad
execute unless score #normal_enabled hc4.sys matches 0 unless entity @s[tag=hc4_managed] run function hc4:variant/try_normal with storage hc4:variant_profiles values.normal
