# Client Context — The Casaoro & Orion Furniture

_Verified directly against `https://www.thecasaoro.com/` (homepage + subpages) on 2026-12-03._

## 1. Brand Identity & Positioning
- **Brand Name:** The Casaoro, together with **Orion Furniture** ("The Casaoro & Orion Furniture").
- **Tagline / Hero:** *"Designing your dream spaces"* (eyebrow: *"Inspired Interiors"*).
- **Positioning:** Personalized, functional, and stylish interiors; modular furniture and customised interior solutions for **homes, offices, restaurants, and hospitality environments**.
- **Core Values (from `about.php`):**
  1. **Customer First** — prioritize customer needs, trust, and long-term relationships.
  2. **Innovation Driven** — continuous improvement and innovation in design and delivery.
  3. **Always On Time** — timely delivery of quality solutions with precision and consistency.
- **Brand Voice:** Warm, premium, client-centered, craftsmanship-driven. Never salesy, never overly technical or robotic.

## 2. Credibility & Proof Points (Verified from Live Site)
- **Experience:** `21+` Years of experience
- **Client Satisfaction:** `95%` positive feedback
- **Rating & Reviews:** `4.99` rating from `2,488` reviews
- **Capabilities Highlighted:** Space planning & layout (`95%`), Project challenges & solutions (`85%`), Sustainability & eco-friendly features (`75%`)
- **Founder:** Siddharth Sharma
- **Client Testimonials Featured:** Neha Sharma, Sarika

## 3. Product & Service Categories (Exact Website Names)

### Home Furniture
1. **Modular Kitchen**
2. **Wardrobe**
3. **TV Units**
4. **Vanity**
5. **Sofa** (also referenced as *Luxury Sofa* in footer/showcase)
6. **Bed** (also referenced as *Bedroom Furniture* in footer)
7. **Tables**
8. **Shelves**

### Office Furniture
1. **Work Stations**
2. **Director Table**
3. **Manager Table**
4. **Conference Table**
5. **Reception Table**
6. **Office Chairs**, subdivided into:
   - **Executive Chairs**
   - **Manager Chairs**
   - **Director Chairs**

### Interior Design Services
1. **Residential Interior Design** — personalized living spaces tailored to lifestyle and functional needs.
2. **Commercial Interior Design** — professional, functional, and aesthetic business environments.
3. **Furniture and Decor Selection** — expert curation of complementary furniture and decor.

### Portfolio & Reference Sections
- **Projects Showcase (`project.php`):** Modular Kitchen, Wardrobe, Vanity, Luxury Bed, Executive Chair, Shelves, Conference Room, Reception.
- **Before & After (`beforeafter.php`):** Side-by-side interior renovation comparisons.
- **Catalogue:** `CASA ORO CATALOGUE.pdf` (downloadable brochure on site).

## 4. The 4-Step Process ("How We Work")
This workflow forms the structural backbone of **CasaOro Studio**:
1. **01. Initial Consultation** — One-on-one consultation to understand vision, preferences, and requirements. *(Mapped in-app to Oro AI requirement concierge + designer call booking.)*
2. **02. Design Planning** — Selecting materials, layouts, furnishings, and creating **3D renderings**. *(Mapped in-app to 2D Room Planner + one-tap 3D Viewer + finish swapping.)*
3. **03. Project Execution** — Managing and coordinating all manufacturing and installation aspects against approved plans. *(Mapped in-app to Project Tracker stage 3.)*
4. **04. Final Review** — Thorough walkthrough with the client to review the completed space. *(Mapped in-app to Project Tracker stage 4.)*

## 5. Contact & Physical Presence
- **Phone / WhatsApp:** `+91-9990984545`
- **Email:** `Siddharth@theorionfurniture.com`
- **Showroom / Experience Center / Office:** `69/6A, First Floor, Rama Road Industrial Area, New Delhi - 110015` (Near Kirti Nagar Metro Station)
- **Manufacturing Factory:** `Plot No - 52, Bajghera, Sector-112, Gurugram - 122017`

## 6. Stated Business Need (App Scope Alignment)
- Let customers **add and arrange modular furniture items in 2D and 3D themselves** instead of requiring manual designer layout drafts upfront.
- Provide an **AI design concierge ("Oro")** that greets in CasaOro's warm voice, briefs the customer on services and the 4-step process, collects project requirements conversationally, and **books a real consultation call with a designer** via the backend.
- Provide **authentication & role-based authorization** for `customer`, `designer`, and `admin` roles (including an in-app admin panel for lead briefs, call bookings, catalog CRUD, and role management).

## 7. Verification Notes & Discrepancies Flagged vs. Section 2
All core Section 2 facts (brand, tagline, 21+ years, 95% feedback, 4.99 / 2,488 reviews, categories, 4-step process, phone, email, New Delhi office, Gurugram factory) are **100% confirmed** on `https://www.thecasaoro.com/`.

Minor website template artifacts observed during verification (excluded from app copy/seed data):
- `about.php` contains leftover theme-template team names (`harry R. blackston`, `alexa brook`, `suzen hilly`) and one Latin placeholder sentence under *Our Values* alongside the real founder (`Siddharth Sharma`) and real values (`Customer First`, `Innovation Driven`, `Always On Time`). Our app and AI agent will **never** surface those template artifacts.
- Several office project pages (`conferenceroom.php`, `directortable.php`, `manager.php`, `reception.php`, `directorchair.php`, `executivechair.php`, `managerchair.php`) display a static metadata tag `category: residential interior renovation` from the site template; in CasaOro Studio, these items are properly categorized under **Office**.
- The downloadable catalogue URL (`images/files/CASA ORO CATALOGUE.pdf`) contains spaces and should be URL-encoded if ever linked externally.
