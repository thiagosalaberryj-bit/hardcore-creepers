function hc4:prob/draw
execute if score #chosen hc4.sys matches 0 run function hc4:variant/normal
execute if score #chosen hc4.sys matches 1 run function hc4:variant/acechador
execute if score #chosen hc4.sys matches 2 run function hc4:variant/emboscador
execute if score #chosen hc4.sys matches 3 run function hc4:variant/demoledor
execute if score #chosen hc4.sys matches 4 run function hc4:variant/cazador
execute if score #chosen hc4.sys matches 5 run function hc4:variant/kamikaze
execute if score #chosen hc4.sys matches 6 run function hc4:variant/fantasma
execute if score #chosen hc4.sys matches 7 run function hc4:variant/corruptor
execute if score #chosen hc4.sys matches 8 run function hc4:variant/tempestad
