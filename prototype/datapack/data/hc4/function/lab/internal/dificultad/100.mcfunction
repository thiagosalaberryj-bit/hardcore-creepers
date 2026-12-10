scoreboard players set #override hc4.sys 100
function hc4:prob/update_difficulty
tellraw @s {"text":"Dificultad manual fijada en 100. Para probar auto, usa /function hc4:auto.","color":"green"}
