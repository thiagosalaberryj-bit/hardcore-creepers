scoreboard players set #override hc4.sys 25
function hc4:prob/update_difficulty
tellraw @s {"text":"Dificultad manual fijada en 25. Para probar auto, usa /function hc4:auto.","color":"green"}
