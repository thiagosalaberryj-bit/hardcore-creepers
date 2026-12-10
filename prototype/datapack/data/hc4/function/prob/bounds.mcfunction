execute if score #appearance_d hc4.sys matches ..24 run function hc4:prob/initial
execute if score #appearance_d hc4.sys matches 25..39 run function hc4:prob/segment0
execute if score #appearance_d hc4.sys matches 40..99 run function hc4:prob/segment1
execute if score #appearance_d hc4.sys matches 100..174 run function hc4:prob/segment2
execute if score #appearance_d hc4.sys matches 175..249 run function hc4:prob/segment3
execute if score #appearance_d hc4.sys matches 250.. run function hc4:prob/segment4
execute if predicate hc4:storm run function hc4:prob/storm
