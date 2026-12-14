tag @s add hc4_test
tag @s add hc4_blast
function hc4:variant/normal
tag @s remove hc4_fullskill
data merge entity @s {NoAI:1b,ignited:1b,PersistenceRequired:1b}
