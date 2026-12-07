## Hardware Repair Manual (RepairPro)

Acest proiect va presupune crearea unui gestionar de manuale de utilizare. Scopul aplicației îl reprezintă agregarea a mai multor manuale de utilizare pentru diferite dispozitive mobile pentru un acces facil la manualele de reparații


### Structura aplicației

În cadrul acestui proiect se vor folosi următoarele șabloane de proiectare cu explicațiile după cum urmează:

#### Composite pattern:
Întrucât structura manualelor de utilizare se poate descrie ca un arbore am folosit modelul Composite pentru a permite suficientă flexibilitate în structurarea unui manual de utilizare


#### Command pattern
Pentru a degreva controllerul de procesarea efectivă a comenzilor primite de la API și pentru a facilita testarea, s-a folosit Command pattern pentru a izola operațiile efective
