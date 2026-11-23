# كيف يستخدم الفريق جزئية الشخص ١

## الشخص ٢ (Main thread)
في كل وحدة زمن:
1. `data.syncLongTerm()` قبل أي قرار جدولة
2. اختيار العملية من `data.getReadySnapshot()` ثم `data.dispatch(p)`
3. بعد تنفيذ وحدة زمن: `data.advanceClock()`
4. إذا خلصت العملية: `data.terminate(p)`، وإذا انقطعت (RR): `data.addToReady(p)`
5. الإنهاء لما `data.allFinished()` ترجع true

حقول جاهزة للـ starvation في PCB: `readyEntryTime` و `readyCountOnEntry` و `starved` و `originalPriority`.

## الشخص ٣ (Medium-Term)
- `data.getMemoryUtilization()` للنسبة
- `data.suspend(p)` و `data.resume(p)` ينقلان العملية ويحدّثان الذاكرة والحالة
- `data.getReadySnapshot()` و `data.getSuspendSnapshot()` لاختيار الضحية
