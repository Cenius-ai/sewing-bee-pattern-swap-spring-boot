# Using Sewing Bee Pattern Swap

Sign in at <http://localhost:8080/login> with **cenius@cenius.ai / cenius**. Every screen below is
reachable from the top bar; nothing is hidden behind an admin area.

## 1. Browse patterns by the size you sew

1. Open **Patterns** in the top bar.
2. Type `12` into *Size you sew* and press **Apply filters**.
3. The result count line updates, and only patterns whose size range brackets 12 stay in the table —
   a 6–16 shirt matches, a coat listed as 18–22 does not.
4. Add a garment type (*Dress*) and a keyword (*Deer*) to narrow further. The filters are in the URL, so
   reloading or bookmarking the page keeps them.
5. A combination with no matches explains that nothing matches and offers **Clear the filters**.

## 2. Ask for a pattern

1. Open any pattern you do not own, for example *Deer & Doe Myosotis dress*.
2. Write a note ("I can swap you a Liberty lawn bundle") and press **Request this pattern**.
3. The panel now shows your request as **Pending**, and the request appears under **Requests → Requests you
   sent**. While it is pending you can withdraw it.
4. Asking twice for the same listing is refused with an inline note; you cannot request your own listing.

## 3. Answer a request as the owner

1. Open **Requests**. *Requests on your listings* shows pending requests with the requester's name, city
   and note.
2. Press **Accept**: the request becomes **Accepted**, the listing is marked **Swapped** everywhere, and
   every other pending request on that listing is automatically **Declined**.
3. Press **Decline** instead and the listing stays available for other members.

The seeded data gives you both situations on sign-in: two members have asked for the Grainline Archer
shirt (one on the demo account), so accepting one shows the automatic decline of the other.

## 4. List a pattern or a fabric bundle

1. Press **Add a pattern** (top right of the dashboard or the catalogue).
2. Fill in the title, garment type and size range, then **Add to the catalogue**. A largest size smaller
   than the smallest is rejected inline and your typed values are kept.
3. The new listing appears in the catalogue, on the dashboard with an **Available** badge, and on its own
   detail page with a colour swatch derived from the title.
4. **Edit listing** changes it; **Delete pattern** asks for confirmation, removes the listing and withdraws
   any pending requests on it.
5. Fabric bundles work the same way under **Fabric → Add a bundle** (fibre, colour, piece count, total
   metres), with fibre and colour filters on the grid.

## 5. Post what you are making

1. Open **Meetings** and pick the next meeting.
2. Under **Post your project**, add a title, the pattern used, notes and a status (planning / in progress /
   finished), then **Add my project**.
3. Your project is listed with your name and status; the meeting's project count increases. Only your own
   projects show **Edit** and **Delete** controls.
4. The dashboard's *Next bee meeting* card shows your projects for that meeting, or invites you to post one.

## 6. The dashboard

`/dashboard` answers "what needs me now?" in four blocks: requests waiting on your answer (with accept and
decline), the swaps you asked for (with withdraw), your listings with status badges, and the next meeting
with your projects. A brand-new member sees a written prompt and a working link in every block.

## Keyboard and screen reader notes

Every control is a real link, button or form field; tab order follows reading order; `:focus-visible`
draws a 2px ring; the top bar marks the current section with `aria-current="page"`; form errors appear at
their field and in a summary with `role="alert"`; flash confirmations use `role="status"`.
