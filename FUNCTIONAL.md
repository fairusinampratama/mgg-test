# Functional Overview

This system helps council staff manage customer appeals.

A customer sends an appeal, such as disputing a fine. The appeal includes their name, a subject, their message, and the time it was submitted.

New customer appeals do not appear immediately on the staff page. A background process regularly brings new appeals into the staff workflow. Once copied across, staff can see the appeal in the intranet page with its current status.

Staff can open an appeal, read the customer message, and send an officer response. After the officer responds, the appeal changes to `AWAITING CUSTOMER`. This means the council is waiting for the customer to reply or provide more information.

If the customer does not reply within 7 days after the officer response, the appeal closes itself automatically. The appeal is marked as closed and records the reason: `auto-closed: no customer reply`.

The staff page shows each appeal, its status, the customer, the subject, and when it was last updated.
