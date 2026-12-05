# Namibia Property & Construction Marketplace

## End-to-End Business, Product and Technical Blueprint

**Document version:** 1.0\
**Prepared:** 3 December 2026\
**Status:** Strategic blueprint for validation and implementation\
**Working product name:** NamBuild Property (placeholder; conduct
trademark, company-name and domain checks before adopting)\
**Market:** Namibia, all 14 regions\
**Business model:** Hybrid marketplace + subscription SaaS + optional
branded websites

------------------------------------------------------------------------

## 1. Executive decision

Build a national, mobile-first property and construction marketplace
where people can discover property across Namibia and where property
businesses can manage listings, showcase completed projects and receive
enquiries.

The platform should support these provider types:

-   Estate agencies and individual property practitioners.
-   Property developers.
-   Construction companies and house builders.
-   Landlords and property managers.
-   Private owners and authorised sellers.
-   Architects and building designers as portfolio/service providers
    (not necessarily property listers).

The platform has two connected products:

1.  **Public marketplace:** searchable property listings, maps, company
    profiles, project portfolios, media tours and enquiry tools.
2.  **Business workspace:** listing management, company pages, leads,
    analytics, team access, billing and optional custom-domain websites.

The recommended commercial model is **hybrid**: - A free or low-cost
entry tier helps build inventory. - Paid subscriptions unlock more
active listings, rich media, analytics, lead tools and team functions. -
A branded mini-site is included in selected plans. - A fully
custom-domain website is an optional setup and recurring service. -
Featured placements and media-production services are additional revenue
streams.

### Strategic positioning

Do not position the product as merely "another property portal" or "a
cheap MyProperty clone". Position it as:

> **The Namibian property and building-project platform: find properties
> by town or distance, compare providers, explore real projects and
> contact the people behind them.**

The strongest differentiators should be: 1. Nationwide town, suburb and
radius search. 2. Dedicated construction-company and developer
portfolios. 3. Better property presentation: photos, floor plans, video
and optional 360° tours. 4. Transparent listing freshness and
availability. 5. Simple, affordable self-service tools designed for
mobile use. 6. One listing record powering both the marketplace and a
provider's branded mini-site. 7. Lead tracking that demonstrates value
to paying businesses. 8. Local onboarding and support.

**Important:** "All Namibia from launch" should mean the data model,
search and product support all 14 regions from day one. It should not
mean spending heavily to acquire inventory in every town before
product-market fit. Launch nationally with a staged supply-onboarding
programme.

------------------------------------------------------------------------

## 2. Market evidence and opportunity

### 2.1 Namibia market context

The Namibia Statistics Agency's 2023 Population and Housing Census
counted 3,022,401 people and 756,339 private households. It reported
that 50% of the population lived in urban areas. The census covers all
14 regions.

Regional population figures published by the NSA include:

  Region           Population (2023 census)
  -------------- --------------------------
  Khomas                            494,605
  Ohangwena                         337,729
  Omusati                           316,671
  Oshikoto                          257,302
  Erongo                            240,206
  Oshana                            230,801
  Otjozondjupa                      220,811
  Kavango East                      218,421
  Zambezi                           142,373
  Kavango West                      123,266
  Kunene                            120,762
  //Kharas                          109,893
  Hardap                            106,680
  Omaheke                           102,881

These figures help prioritise outreach and content, but population is
not the same as property demand, purchasing power or the number of
active listings. Validate demand town by town.

### 2.2 Initial geographic coverage

Support all 14 regions in the location database. Seed the location
directory with towns, settlements, suburbs and known neighbourhoods,
then allow administrators to correct and expand it.

Suggested initial town coverage includes:

-   **Khomas:** Windhoek, Okahandja (confirm administrative region in
    the location dataset; do not hard-code assumptions).
-   **Erongo:** Walvis Bay, Swakopmund, Henties Bay, Arandis, Omaruru,
    Karibib, Usakos.
-   **Oshana:** Oshakati, Ongwediva, Ondangwa.
-   **Oshikoto:** Tsumeb, Omuthiya, Outjo (verify regional assignment).
-   **Otjozondjupa:** Otjiwarongo, Grootfontein, Okahandja.
-   **Kavango East:** Rundu.
-   **Zambezi:** Katima Mulilo.
-   **//Kharas:** Keetmanshoop, Lüderitz, Oranjemund.
-   **Hardap:** Mariental, Rehoboth (verify regional assignment),
    Aranos.
-   **Omaheke:** Gobabis.
-   **Kunene:** Opuwo, Khorixas.
-   **Ohangwena:** Eenhana, Helao Nafidi.
-   **Omusati:** Outapi, Oshikuku.
-   **Kavango West:** Nkurenkuru.

This is a starter list, not an authoritative gazetteer. Import and
verify administrative hierarchy from reliable Namibian sources and
maintain aliases, spelling variants and language variants.

### 2.3 Digital access and product implications

Government material citing national ICT indicators reports 4G population
coverage of 88.4%, but coverage varies substantially by region. The 2023
census also reported differences in smartphone ownership between urban
and rural populations.

Product implications: - Mobile-first, responsive web application; do not
require an app installation. - Fast pages, responsive image sizes, lazy
loading and low-bandwidth mode. - Allow draft listing creation and
upload retries on unstable connections. - Compress media and show upload
progress. - Make WhatsApp and phone contact options prominent. - Do not
make a 360° tour mandatory to understand a listing. - Provide text
specifications and multiple ordinary photos as the baseline experience.

------------------------------------------------------------------------

## 3. Competitor landscape

Competitor prices and features change. The figures below are public
advertised prices found during research on 3 December 2026; confirm
directly before making pricing decisions or publishing comparisons.

### 3.1 Direct competitors and adjacent products

  ------------------------------------------------------------------------
  Competitor              Public positioning /    Strategic implication
                          advertised offer        
  ----------------------- ----------------------- ------------------------
  MyProperty Namibia      Advertises N\$500/month Strong benchmark for
                          through Entegral Base   agent reach, portal
                          or N\$850/month via     presence and profile
                          selected external       websites. Compete on
                          service providers.      construction portfolios,
                          Includes agent/listing  affordability, lead
                          exposure and a          transparency and easier
                          configurable profile    workflows---not just
                          website.                price.

  PropFlow / 4u2c.estate  Portal Lite advertised  Important low-price
                          at N\$249/month for up  competitor. A lower
                          to 25 active listings   price alone is not
                          plus N\$249 setup. Full enough; offer a clear
                          PropFlow advertised at  construction/developer
                          N\$550 per agent/month  workflow and simple
                          plus N\$750 setup;      pricing.
                          includes broader agency 
                          tools and branded       
                          mini-site.              

  NamTracks               Free plan with one      Competes directly on
                          photo and no contact    tiered listings and
                          buttons; Agent Starter  flexible downgrade.
                          N\$299/month for up to  Consider a genuinely
                          10 listings; Agent Pro  useful free tier and
                          N\$699/month for        simple cancellation.
                          unlimited listings.     

  RealEstate.co.na        Property classifieds    Competes on general
                          marketplace covering    listing discovery and
                          sale and rental         established portal
                          listings, including     positioning.
                          private sellers and     Differentiate with
                          brokers. Visitor search verified business
                          is free.                profiles, project
                                                  portfolios and rich
                                                  media.

  PropertyNews.com.na     Property portal with    Competes on breadth of
                          residential,            inventory and listing
                          agricultural,           presentation. Study its
                          commercial and other    filters and data
                          categories; displays    quality.
                          property inventory and  
                          agency/agent            
                          attribution.            

  Unqo Properties         Agent-focused platform; Competes on agent
                          advertises a 90-day     onboarding, verification
                          free trial, then        and portfolio
                          N\$299/month for        management. Avoid making
                          independent agents and  the product agent-only.
                          N\$499/month for an     
                          agency base plan plus   
                          N\$150 per additional   
                          seat.                   
  ------------------------------------------------------------------------

### 3.2 What competitors already do well

Do not assume the market is empty. Existing platforms already offer
several capabilities: - Search by town, suburb, price, property type and
bedrooms. - Agent and agency profiles. - Listing portals and featured
listings. - Mini-sites or profile websites. - Mobile listing
management. - WhatsApp or email lead delivery. - Agent verification and
professional profiles. - Some AI listing assistance and agency
management functions.

Therefore, a basic listing portal is not a defensible product.

### 3.3 Where to differentiate

Build a product that serves the full property supply chain, not only
traditional estate agents.

**Construction and developer focus** - Company portfolio of completed
and current projects. - "Built by" and "developer" attribution on each
project. - House plans, building specifications and available
finishes. - Development phases and units available. - Enquiry forms for
custom builds. - "Build on my plot" service enquiry. -
Request-a-quotation workflow for construction services. - Project
status: planning, under construction, completed, available.

**Better buyer experience** - Town/suburb search and radius search. -
Map/list split view. - Compare up to three properties. - Save searches
and favourites. - Listing update date and availability confirmation. -
Report listing / report suspicious provider. - Clear distinction between
verified identity, verified business and verified property authority.

**Better seller experience** - Easy listing wizard. - WhatsApp lead
tracking. - Listing performance dashboard. - Scheduled listing refresh
prompts. - Social sharing cards. - Optional branded website with custom
domain.

**Trust** - First-listing manual review. - Business and contact
verification. - Proof-of-authority workflow for property listings. -
Duplicate detection. - Listing expiry and reconfirmation. - Transparent
moderation and dispute process.

### 3.4 Competitive strategy

Do not claim to be "Namibia's number one" or "the cheapest" without
evidence. Use a measurable promise:

> Affordable property exposure, better project presentation and clearer
> enquiry tracking for Namibia's property and construction businesses.

The goal is to win a narrow initial customer segment---builders and
developers who want to showcase homes and projects---while supporting
ordinary estate listings on the same platform.

------------------------------------------------------------------------

## 4. Customer segments and jobs to be done

  -----------------------------------------------------------------------
  Segment                 Main problem            Product value
  ----------------------- ----------------------- -----------------------
  Construction company    Work is shown through   Branded company page,
                          scattered WhatsApp      projects, house plans,
                          posts and social pages; video, quote enquiries.
                          difficult to present a  
                          complete portfolio.     

  Property developer      Needs to market         Development pages, unit
                          multiple units and      availability, enquiry
                          phases consistently.    capture and campaign
                                                  analytics.

  Estate agency           Needs exposure, listing Searchable listings,
                          management and          team accounts, leads,
                          qualified enquiries.    branded profile and
                                                  analytics.

  Independent property    May not afford a large  Affordable solo plan
  practitioner            monthly platform cost.  and mobile listing
                                                  management.

  Landlord / property     Needs rental enquiries  Rental listings,
  manager                 and availability        enquiry management and
                          updates.                availability status.

  Private seller          Wants to advertise      Guided listing,
                          without building a      identity/authority
                          website.                checks and direct
                                                  contact.

  Buyer / tenant          Wants relevant, current Search, map, filters,
                          property in a chosen    saved searches and
                          location.               direct enquiries.

  Person planning a build Wants to compare        Builder directory,
                          builders and request    portfolios, service
                          estimates.              areas and quote
                                                  requests.
  -----------------------------------------------------------------------

### 4.1 Do not treat all accounts as the same

Use an account model with roles: - Individual seller. - Landlord. -
Agent. - Agency administrator. - Developer. - Construction company. -
Staff member. - Platform moderator. - Platform administrator.

A company can have multiple users and multiple business functions. A
construction company may also be a developer or seller.

------------------------------------------------------------------------

## 5. Product scope and feature specification

### 5.1 Public marketplace

**Homepage** - Search input: town, suburb, area or keyword. - Buy / rent
/ new development / building services tabs. - Property type, price range
and location quick filters. - Featured properties, recently added
properties and featured builders. - Browse all regions and towns. -
Trust and safety explanation. - Clear listing CTA for providers.

**Search results** - List view and map view. - Filters: region, town,
suburb, radius, sale/rent, category, price, bedrooms, bathrooms,
parking, erf size, floor area, furnished, availability, new development,
verified provider, video/virtual tour. - Sort by newest, price low-high,
price high-low, relevance and distance. - Pagination or cursor-based
loading. - Show result count and active filters. - Empty state with
nearby towns and ability to widen radius. - Shareable URLs preserving
filters.

**Property detail** - Image gallery with optimized images. - Price and
price status (fixed, negotiable, POA, rental amount/period). - Location
and map; exact address visibility controlled by provider and privacy
rules. - Description and structured specifications. - Bedrooms,
bathrooms, parking, floor area, erf size, property type. - Sale/rent
status and availability date. - Floor plan and downloadable brochure, if
supplied. - Video walkthrough. - Optional 360° tour. -
Developer/builder/agent profile. - Call, WhatsApp, email and enquiry
form. - Similar properties. - Report listing. - Last confirmed date and
listing reference.

**Provider profile** - Company name, logo, cover image, description and
contact details. - Service areas and office location. - Business
verification status. - Team members where appropriate. - Completed
projects and current developments. - Active listings. - Reviews only
after a controlled review system is implemented; do not launch
unmoderated public ratings.

**Builder directory** - Search by service area, town, services and
company type. - Service categories: residential construction,
renovations, roofing, plumbing, electrical, architecture, quantity
surveying, paving, landscaping, building materials, etc. - Portfolio
images and completed projects. - Request a quote. - Clearly label paid
promotion.

### 5.2 Construction project pages

A project is different from an ordinary property listing.

Project fields: - Project title and project type. - Builder/developer. -
Location (town, suburb, optional coordinates). - Project stage. -
Completion date or estimated completion. - Number of units (optional). -
Available units linked to property listings. - Project description. -
Construction stages and gallery. - Plans, specifications and
brochures. - Contact / request information.

Project stage values: `concept`, `planning`, `under_construction`,
`completed`, `on_hold`, `cancelled`.

### 5.3 Business dashboard

Dashboard navigation: - Overview. - Listings. - Projects. - Enquiries. -
Company profile. - Team. - Analytics. - Subscription and invoices. -
Website / branding. - Settings and verification.

Core functions: - Create/edit/archive listing. - Save drafts. - Upload
and reorder photos. - Upload video, floor plans and brochures. - Preview
before publishing. - Set availability and price. - Duplicate a listing
as a starting point. - Assign listing to a team member. - View enquiry
history and status. - Export leads with consent and appropriate access
controls. - See views, contact clicks and enquiry conversion. - Renew,
downgrade or cancel plan. - Add custom domain on eligible plan.

### 5.4 Enquiry and lead management

Every enquiry should be stored as a lead, even if the user chooses
WhatsApp or phone.

Lead fields: - Listing/project/provider. - Enquirer name and contact
method. - Message. - Preferred contact channel. - Consent and privacy
notice version. - Created timestamp. - Assigned staff member. - Status:
`new`, `contacted`, `viewing_arranged`, `quoted`, `won`, `lost`,
`spam`. - Internal notes. - Source campaign / UTM tags.

For WhatsApp: - Use a click-to-chat link with a prefilled message. -
Track the click event before opening WhatsApp. - Do not claim that a
message was sent or read; the platform only knows that the user
clicked. - Do not scrape private WhatsApp data.

### 5.5 Virtual walkthrough strategy

Build in stages:

**MVP** - Upload MP4/WebM video. - Video poster image. - Optional
YouTube/Vimeo embed only where provider has permission. - Limit file
size and duration; transcode to web-friendly formats where necessary.

**Phase 2** - 360° panorama viewer using a proven web viewer. - Support
multiple panorama scenes and room labels. - Mobile gyroscope interaction
where browser/device permits. - Fallback to drag-to-look interaction.

**Phase 3** - Guided room-to-room tour. - Tour analytics. - Professional
capture service partnerships.

Do not build a proprietary 3D reconstruction engine in the first
release. Do not require special cameras.

------------------------------------------------------------------------

## 6. Location, town and distance search

This is a core product capability and must be designed correctly from
the start.

### 6.1 Location hierarchy

Store location entities independently of listings:

`Country → Region → Town/Settlement → Suburb/Neighbourhood`

Each location should have: - Canonical name. - Slug. - Parent
location. - Location type. - Region reference. - Optional centroid
latitude/longitude. - Optional polygon/geofence. - Alternative names and
spelling variants. - Active/inactive state. - Source and verification
status.

Do not hard-code town names into frontend dropdowns. Store them in the
database so administrators can add and correct locations without a code
release.

### 6.2 Search modes

1.  **Town search:** user selects Windhoek, Swakopmund, Rundu, etc.
2.  **Suburb search:** user selects a specific suburb.
3.  **Nearby search:** user chooses a distance around a selected town or
    map point.
4.  **Current-location search:** only after explicit browser permission;
    never require location permission to use the site.
5.  **Map-drawn search:** user pans/zooms and searches the visible map
    area.

Radius options can begin with 5, 10, 25, 50 and 100 km. These are
product options, not promises that every town has listings.

### 6.3 Distance semantics

Clearly label distance as **straight-line distance** unless road-network
routing is actually implemented. Do not display "10 km away" without
explaining the reference point.

For town searches: - Use the selected town/suburb centroid as the
default reference point. - Let users optionally move the search pin. -
Search within the selected radius. - If no results exist, offer nearby
towns or a wider radius.

For current location: - Ask permission only after the user selects "Near
me". - Do not store precise user coordinates by default. - Do not expose
a private property's exact coordinates publicly unless the listing owner
explicitly chooses that.

### 6.4 Geospatial implementation

Use PostgreSQL with PostGIS.

-   Store listing coordinates as `geography(Point, 4326)` or a suitable
    PostGIS geometry.
-   Add a GiST index.
-   Use `ST_DWithin` for radius filtering.
-   Use `ST_Distance` for distance sorting.
-   Validate coordinate ranges and prevent invalid coordinates.
-   Do not geocode every page view; geocode at listing creation/update.
-   Keep a geocoding provider abstraction so the provider can change.

Example SQL concept:

``` sql
SELECT id,
       ST_Distance(location, ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography) AS distance_m
FROM listings
WHERE status = 'published'
  AND ST_DWithin(
    location,
    ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography,
    :radius_m
  )
ORDER BY distance_m ASC;
```

### 6.5 Map provider

Recommended starting point: - MapLibre GL JS for map rendering. -
OpenStreetMap-compatible map tiles from a provider with a suitable
commercial service agreement. - PostGIS for authoritative radius
queries.

Do not rely on the public OpenStreetMap tile servers for a commercial
production workload; their tile usage policy is not a free unlimited
tile-hosting service. Choose a hosted tile provider or operate an
appropriate service.

------------------------------------------------------------------------

## 7. Business model and pricing

### 7.1 Pricing principles

The goal is to be more affordable than major paid packages while
retaining enough margin to pay for storage, media processing, support,
payment fees and customer acquisition.

Do not underprice blindly. A N\$49 subscription with large video storage
and unlimited support can lose money.

Use: - Monthly and annual billing. - Annual discount only after monthly
pricing is validated. - Clear active-listing limits. - Clear media
limits. - No hidden setup fees. - Simple cancellation and downgrade. -
Listing remains saved after downgrade but may be unpublished or reduced
to free-tier visibility according to clearly disclosed rules.

### 7.2 Proposed launch pricing (test, not final)

All prices below are proposed in Namibian dollars and must be tested
with actual customers. Clarify VAT treatment with an accountant before
publishing.

  -------------------------------------------------------------------------------
  Plan                    Proposed price Target customer         Main limits /
                                                                 benefits
  ---------------- --------------------- ----------------------- ----------------
  Public / Buyer                    Free Buyers and tenants      Search, save
                                                                 favourites,
                                                                 contact
                                                                 providers

  Free Provider                     N\$0 New/private provider    1 active
                                                                 listing, basic
                                                                 profile,
                                                                 standard
                                                                 moderation

  Solo                       N\$99/month Individual              Up to 5 active
                                         seller/landlord/agent   listings, basic
                                                                 stats, enquiry
                                                                 delivery

  Starter Business          N\$199/month Small builder/agency    Up to 15 active
                                                                 listings,
                                                                 company page, 1
                                                                 team seat, photo
                                                                 gallery

  Growth                    N\$349/month Active agency/developer Up to 50 active
                                                                 listings, 5
                                                                 seats, video
                                                                 allowance,
                                                                 analytics, lead
                                                                 management

  Pro                       N\$599/month Larger business         Up to 150 active
                                                                 listings, 10
                                                                 seats, branded
                                                                 mini-site,
                                                                 advanced
                                                                 analytics

  Enterprise                       Quote Large group/developer   Custom seats,
                                                                 feeds,
                                                                 onboarding,
                                                                 support and SLA
  -------------------------------------------------------------------------------

**Custom website add-on** - Setup from N\$1,500--N\$3,500 depending on
scope. - Hosting, updates and support from N\$99--N\$249/month. - Domain
registration billed separately at actual cost plus disclosed
administration if applicable. - Custom development quoted separately.

These are deliberately aggressive entry prices relative to publicly
advertised competitor plans. Do not promise that they are the lowest in
Namibia. Revisit after 20--30 customer interviews and cost modelling.

### 7.3 Feature gating

Avoid arbitrary feature gates that frustrate small customers.

Good limits: - Active listings. - Team seats. - Monthly video
storage/processing. - Number of custom domains. - Advanced analytics
retention. - Bulk upload/API feeds. - Priority support.

Do not gate basic enquiry contact behind a paid plan for every listing
if that makes the marketplace unattractive to buyers.

### 7.4 Additional revenue

-   Featured listing for 7/14/30 days.
-   Sponsored town or category placements.
-   Featured builder profile.
-   Developer launch campaigns.
-   Social media listing packs.
-   Professional photography/video services through partners.
-   360° tour capture through partners.
-   Custom website design.
-   Data feeds / API access for larger clients.
-   Lead-routing and CRM integrations later.

Sponsored content must be visibly labelled. Ranking must not secretly
imply that a paid listing is the best or most trustworthy property.

### 7.5 Unit economics to monitor

For each paid account, calculate:

`Gross margin = (subscription revenue - variable costs) / subscription revenue`

Track: - Payment processing cost. - Image/video storage and delivery. -
Transcoding cost. - Support minutes per account. - Sales/onboarding
cost. - Monthly churn. - Customer acquisition cost (CAC). - Revenue per
account (ARPA). - Lifetime value (LTV), using actual retention data.

Do not use a large LTV/CAC claim until sufficient cohort data exists.

------------------------------------------------------------------------

## 8. Recommended technology stack

### 8.1 Best language choice

**Use TypeScript as the primary application language.**

Reason: - One language across frontend, backend API and shared
validation/types. - Strong ecosystem for production web applications. -
Good developer tooling and type checking. - Works well with modern
React/Next.js, PostgreSQL libraries and payment integrations. - Easier
to maintain as a solo developer than splitting the initial product
across multiple languages.

Use SQL for database migrations, indexes and geospatial queries. Use
small Python jobs only if a future media/AI workflow genuinely benefits
from Python; do not introduce a second backend language without a
reason.

### 8.2 Recommended stack

  -----------------------------------------------------------------------
  Layer                   Recommendation          Reason
  ----------------------- ----------------------- -----------------------
  Language                TypeScript              Shared types and broad
                                                  ecosystem

  Web framework           Next.js (App Router)    SEO-friendly public
                                                  pages plus
                                                  authenticated dashboard

  UI                      React + Tailwind CSS +  Responsive, consistent
                          accessible component    UI
                          system                  

  Forms/validation        Zod + React Hook Form   Shared schema
                                                  validation

  Database                PostgreSQL              Reliable relational
                                                  data

  Geospatial              PostGIS                 Town radius and map
                                                  search

  ORM/query layer         Drizzle ORM or Prisma   Typed data access; keep
                                                  raw SQL for PostGIS
                                                  where needed

  Authentication          Supabase Auth or a      Avoid writing
                          well-supported managed  password/security
                          auth service            infrastructure

  File storage            S3-compatible object    Images, video and
                          storage,                documents
                          e.g. Cloudflare R2 or   
                          Supabase Storage        

  Image processing        Sharp / managed image   Responsive image
                          transformation          variants

  Video                   Managed transcoding or  Avoid tying up web
                          queued FFmpeg worker    requests

  Maps                    MapLibre GL JS +        Flexible map UI
                          commercial tile         
                          provider                

  Search                  PostgreSQL              Lower complexity and
                          full-text/trigram       cost
                          search initially        

  Background jobs         Managed queue or        Email, media, expiry
                          database-backed job     and reminders
                          queue                   

  Email                   Transactional email     Verification and
                          provider                notifications

  Error monitoring        Sentry or equivalent    Production
                                                  observability

  Analytics               Privacy-conscious       Measure conversion
                          product analytics +     
                          internal event tables   

  Payments                Local provider after    Namibia-compatible
                          merchant eligibility    collections
                          review; fallback        
                          invoicing/manual        
                          reconciliation          
                          initially               

  Hosting                 Managed Node hosting +  Reduce operations
                          managed PostgreSQL      burden

  CI/CD                   GitHub Actions          Automated checks and
                                                  deployment
  -----------------------------------------------------------------------

### 8.3 Architecture recommendation

Start with a **modular monolith**, not microservices.

One deployable application with well-separated modules: - Identity and
access. - Organisations and memberships. - Locations. - Listings. -
Projects and developments. - Media. - Search. - Leads. - Subscriptions
and billing. - Notifications. - Moderation and trust. - Analytics. -
Custom websites/domains.

Why: - Lower hosting and operational complexity. - Easier local
development. - Easier database transactions. - Faster delivery for a
small team. - Modules can be extracted later only when real scaling
requirements justify it.

### 8.4 High-level architecture

``` text
Browser / Mobile Web
        |
        v
Next.js Application
  | Public SEO pages
  | Provider dashboard
  | Admin dashboard
  | API / server actions
        |
        +------ PostgreSQL + PostGIS
        |
        +------ Object storage (images/video/documents)
        |
        +------ Background job queue
        |          | image processing
        |          | video transcoding
        |          | expiry reminders
        |          | email notifications
        |
        +------ External services
                   | map tiles/geocoding
                   | email/SMS/WhatsApp links
                   | payment provider
                   | analytics/error monitoring
```

### 8.5 Why not build a native mobile app first?

A responsive web app is faster to distribute and easier to index in
search engines. Buyers should be able to open a listing link from
WhatsApp without installing anything.

Build a native app only after usage data shows a clear need for push
notifications, offline workflows or frequent field use.

------------------------------------------------------------------------

## 9. Core data model

Use UUID primary keys, UTC timestamps, soft deletion where appropriate
and explicit ownership relationships.

### Main entities

**users** - id - email - phone - full_name - auth_provider_id - status -
created_at

**organisations** - id - legal_name - display_name - slug -
organisation_type - description - logo_media_id - website_url -
public_email - public_phone - verification_status - created_at

**organisation_members** - id - organisation_id - user_id - role -
status

**locations** - id - parent_id - region_code - name - slug - type -
centroid - aliases - source - verified_at

**listings** - id - organisation_id nullable - created_by_user_id -
assigned_user_id nullable - location_id - title - slug - description -
listing_type (`sale`, `rent`, `lease`, `auction`, `service`) -
property_type - price_amount nullable - currency - price_period
nullable - price_status - bedrooms - bathrooms - parking_spaces -
floor_area_m2 - erf_area_m2 - furnished - address_visibility - location
geography point - status - published_at - expires_at -
last_confirmed_at - created_at - updated_at

**projects** - id - organisation_id - location_id - title - slug -
description - project_type - stage - expected_completion - location
geography point - status

**project_units** - id - project_id - listing_id nullable -
unit_reference - unit_type - availability_status

**media** - id - owner_type - owner_id - storage_key - media_type -
mime_type - file_size - width - height - duration_seconds -
processing_status - alt_text - sort_order - created_at

**leads** - id - listing_id nullable - project_id nullable -
organisation_id - user_id nullable - name - email nullable - phone
nullable - message - contact_channel - consent_version - status -
assigned_to_user_id - created_at

**subscriptions** - id - organisation_id - plan_id - provider -
provider_reference - status - current_period_start -
current_period_end - cancel_at_period_end

**plans / plan_entitlements** - Define entitlements in data, not
scattered hard-coded conditionals.

**domains** - id - organisation_id - hostname - verification_token -
status - ssl_status

**verification_records** - id - subject_type - subject_id -
verification_type - status - reviewer_id - reviewed_at - notes

**listing_reports** - id - listing_id - reporter_contact nullable -
reason - details - status - reviewed_by - created_at

**audit_logs** - id - actor_id - organisation_id - action -
entity_type - entity_id - metadata - created_at

### Data integrity rules

-   A published listing must have a valid location and required contact
    route.
-   A listing must have a clear sale/rent/service type.
-   Price must be non-negative; use explicit `POA` or negotiable states
    instead of fake zero prices.
-   A listing can only be edited by its owner organisation or authorised
    user.
-   An organisation member's role must be checked server-side for every
    protected action.
-   Media ownership must be verified before attaching or deleting files.
-   One listing may appear on the marketplace and a branded site; do not
    duplicate the underlying listing record.
-   Store listing status changes and audit important actions.

------------------------------------------------------------------------

## 10. Search, ranking and discovery

### 10.1 Search ranking

Start with transparent relevance: 1. Exact town/suburb match. 2.
Property type and transaction match. 3. Price/bedroom filter match. 4.
Listing freshness. 5. Distance when radius search is selected. 6.
Completeness and verified status.

Paid promotion may create a separately labelled sponsored section. Do
not silently mix paid placement into organic ranking.

### 10.2 Search performance

Start with PostgreSQL indexes: - B-tree on status, listing type,
location ID, price and published date. - GiST on geography point. -
GIN/trigram indexes for text where useful. - Composite indexes based on
measured query patterns.

Only add Elasticsearch/OpenSearch/Meilisearch when real query volume,
relevance requirements or operational metrics justify it.

### 10.3 Saved searches and alerts

Phase 2: - Save filters. - Email alerts for new matching listings. -
Alert frequency controls. - Unsubscribe in every alert. - Prevent
duplicate alerts. - Respect notification consent.

------------------------------------------------------------------------

## 11. SEO and distribution

Property discovery depends heavily on search engines and shareable
links.

Requirements: - Server-render public listing and provider pages. -
Unique title and meta description. - Canonical URLs. - XML sitemaps
segmented by listings, providers, projects and locations. - Structured
data only where it accurately describes the page. - Open Graph/Twitter
sharing cards. - Human-readable URLs. - Noindex dashboard, account,
draft and duplicate filter pages. - Avoid generating thousands of thin
location pages with no real inventory. - Expire or redirect removed
listing pages thoughtfully. - Keep old listing URLs stable where
possible.

Location pages should contain useful, original information and actual
relevant listings---not keyword-stuffed empty pages.

------------------------------------------------------------------------

## 12. Media and performance engineering

### Images

-   Accept JPEG, PNG and WebP; convert where appropriate.
-   Generate thumbnail, card and detail variants.
-   Strip EXIF GPS metadata before public delivery.
-   Validate MIME type and file size.
-   Scan uploads for malicious content where supported.
-   Use signed upload URLs.
-   Store originals privately when necessary.
-   Serve optimized variants through a CDN.

### Video

-   Upload directly to object storage using signed URLs.
-   Queue transcoding jobs.
-   Generate poster images.
-   Use adaptive streaming if usage justifies it.
-   Enforce plan-based storage and duration limits.
-   Never transcode inside a normal web request.
-   Track processing failures and retry safely.

### Performance targets (initial engineering objectives)

-   Public listing pages should feel fast on mid-range Android devices.
-   Keep initial page payload small.
-   Lazy-load galleries and maps.
-   Do not load a map until needed on mobile.
-   Cache public provider and listing pages carefully.
-   Avoid caching private dashboards or lead data publicly.
-   Monitor Core Web Vitals and real-device performance.

------------------------------------------------------------------------

## 13. Trust, verification, moderation and safety

Trust is a core product feature, not a later cosmetic badge.

### Verification levels

Use precise labels: - **Email verified:** email control confirmed. -
**Phone verified:** phone control confirmed. - **Business details
reviewed:** submitted business information checked. - **Professional
registration checked:** only when applicable and independently
checked. - **Listing authority reviewed:** seller/agent supplied
evidence of authority to advertise. - **Property details not
independently verified:** display where appropriate.

Never use a generic "Verified property" badge if only the phone number
was checked.

### Listing review

First listing from a new provider should receive manual review. After
trust is established, use risk-based review and periodic sampling.

Moderation checks: - Duplicate photos/listings. - Suspiciously low
prices. - False contact details. - Misleading location. - Missing
authority to advertise. - Stolen images. - Inconsistent availability. -
Prohibited content or scams.

### User reporting

-   Report listing.
-   Report business.
-   Report suspicious message.
-   Block or restrict abusive accounts.
-   Track moderation outcomes and appeals.

### Listing freshness

-   Ask providers to reconfirm availability periodically.
-   Mark stale listings as "needs confirmation".
-   Automatically unpublish after a disclosed expiry period if not
    reconfirmed.
-   Allow one-click renew/reconfirm.
-   Keep an audit trail.

------------------------------------------------------------------------

## 14. Legal, regulatory and privacy workstream

This section is a product risk checklist, not legal advice. Obtain
advice from a Namibian lawyer and accountant before launch.

### 14.1 Property regulation

The Property Practitioners Act 11 of 2024 is listed by NamibLII as **not
yet commenced** in the version reviewed. It provides for regulation of
property practitioners and related matters. Do not assume it is
irrelevant just because it is not commenced in the source reviewed;
verify the current Gazette and applicable existing rules before launch.

Obtain advice on: - Whether the platform's activities make it a property
practitioner or intermediary. - Whether the platform can accept private
listings and under what controls. - Verification requirements for agents
and agencies. - Advertising claims and professional registration
details. - Whether lead referral, negotiation, transaction facilitation
or commission changes the legal position.

### 14.2 Electronic transactions and consumer protection

The Electronic Transactions Act 2019 has had certain provisions
commenced by Government Notice 182 of 2026, including section 20 and
Chapter 5, effective 15 June 2026. Other parts were still shown as not
commenced in the source reviewed. Obtain current legal advice on the
provisions that apply to the platform, online subscriptions, notices,
electronic records, consumer disclosures and service-provider liability.

### 14.3 Privacy and data handling

Namibia's data-protection framework and policy status can change. Verify
current legislation and commencement status with local counsel and
official sources before collecting identity documents or sensitive
personal data.

Regardless of the statutory position, implement privacy-by-design: -
Publish a privacy notice. - Collect only necessary information. - Define
retention periods. - Obtain consent for optional marketing. - Restrict
staff access to identity documents. - Encrypt data in transit and at
rest. - Keep audit logs. - Provide a process for access, correction and
deletion requests where legally applicable. - Use processor agreements
with hosting, email, analytics and payment providers. - Do not expose
private seller phone numbers unless the seller chooses to publish
them. - Do not publicly expose exact home coordinates by default.

### 14.4 Company and tax administration

Before trading: - Decide on an appropriate Namibian legal entity and
register it with BIPA as advised. - Confirm tax registration and VAT
obligations with NamRA/accountant. - Maintain invoices and subscription
records. - Publish terms of service, acceptable-use policy, privacy
notice, refund/cancellation policy and listing rules. - Obtain insurance
advice where appropriate. - Secure permission for all property images,
floor plans, videos and marketing material.

### 14.5 Platform terms

Terms should clarify: - The provider is responsible for listing accuracy
and authority to advertise. - The platform is a discovery/advertising
technology service unless its role legally changes. - No guarantee of
sale, rental, construction quality or financing. - Users must not
misrepresent property, ownership or professional status. - The platform
can suspend suspicious listings. - Paid placement is labelled. -
Subscription renewal, cancellation and refunds are clear. -
User-generated content licence is limited to operating and promoting the
listing. - Dispute reporting and escalation process.

------------------------------------------------------------------------

## 15. Payments and subscriptions

Do not hard-code a payment provider before confirming that it supports
Namibian merchants, N\$ settlement, recurring billing and the business's
registration type.

Evaluate providers against: - Namibian merchant eligibility. - N\$
acceptance and settlement. - Recurring card/debit-order support. -
Mobile-friendly checkout. - Webhooks and signed event verification. -
Refunds and chargebacks. - Fees and settlement timelines. -
Reconciliation exports. - Support and reliability.

If recurring payments are unavailable or too costly initially: 1. Launch
with monthly invoices and manual proof-of-payment reconciliation. 2.
Provide account reference and invoice number. 3. Automatically remind
users before expiry. 4. Give staff an auditable admin action to mark
payment received. 5. Integrate automated recurring billing when a
suitable provider is confirmed.

Never store card details yourself.

Subscription lifecycle:
`trial → active → past_due → grace_period → suspended → cancelled`

A failed payment should not instantly delete listings. Use a clear grace
period and downgrade policy.

------------------------------------------------------------------------

## 16. Security and access control

Minimum requirements: - Managed authentication; no custom password
storage. - MFA for platform administrators and business owners. -
Role-based access control. - Organisation-level data isolation. -
Server-side authorization on every mutation. - Rate limiting for login,
search, lead and upload endpoints. - CAPTCHA or abuse controls where
needed. - Secure cookies and CSRF protections appropriate to the
framework. - Input validation and output encoding. - SQL injection
protection through parameterized queries. - Content Security Policy. -
Secrets in environment/secret manager, never in source control. - Signed
uploads and controlled file access. - Regular dependency updates. -
Backups and tested restoration. - Audit log for admin access and
moderation. - Incident response procedure.

Threat model: - Fake property listings. - Account takeover. -
Cross-organisation data access. - Malicious media uploads. - Scraping
and spam. - Fake leads. - Payment webhook forgery. - Admin abuse. - Data
leakage through analytics or logs.

------------------------------------------------------------------------

## 17. Admin and operations console

The platform owner needs a real control centre.

Admin modules: - Dashboard: users, providers, listings, enquiries, paid
accounts, revenue. - User and organisation management. - Listing review
queue. - Verification review. - Duplicate/suspicious listing queue. -
Report and dispute management. - Town/suburb/location management. -
Subscription overrides with audit reason. - Featured placement
scheduling. - Content management for homepage and SEO pages. - Support
tickets. - Email/notification logs. - Audit log. - Feature flags and
configuration.

Every privileged action should record actor, time, target, action and
reason.

------------------------------------------------------------------------

## 18. Product design principles

-   Mobile-first, not desktop squeezed onto a phone.
-   Professional and trustworthy, with clear hierarchy.
-   Search should be the primary action on the homepage.
-   Avoid crowded dashboards.
-   Use progressive disclosure for advanced filters.
-   Keep listing creation wizard short and save drafts.
-   Make photo upload easy on Android.
-   Show clear error messages and retry actions.
-   Use accessible colour contrast and keyboard navigation.
-   Use clear currency formatting: `N$ 1,250,000`.
-   Show units: m², bedrooms, bathrooms and parking.
-   Make location and availability obvious.
-   Do not use fake reviews, fake visitor counts or fabricated scarcity.

### Core pages

Public: 1. Home. 2. Search results. 3. Property detail. 4. Town/region
directory. 5. Builder directory. 6. Builder profile. 7.
Project/development detail. 8. Pricing. 9. About. 10. Help and safety.
11. Contact. 12. Legal pages.

Authenticated: 1. Sign in/register. 2. Onboarding. 3. Business
dashboard. 4. Listing editor. 5. Project editor. 6. Enquiry inbox. 7.
Analytics. 8. Billing. 9. Team. 10. Website/domain settings.

Admin: 1. Admin overview. 2. Review queues. 3. Users/organisations. 4.
Listings/projects. 5. Locations. 6. Billing. 7. Reports. 8. Audit logs.

------------------------------------------------------------------------

## 19. MVP: what to build first

The MVP must prove that people can find relevant property and providers
can publish listings and receive enquiries.

### MVP must-have

**Public** - Homepage and search. - Search by region/town/suburb. -
Property filters. - Listing detail page. - Company profile. -
Contact/WhatsApp/enquiry form. - Responsive mobile UI. - SEO metadata
and sitemap.

**Provider** - Registration/login. - Organisation profile. - Listing
create/edit/draft/publish. - Photo uploads. - Listing status and
expiry. - Basic enquiry inbox. - Basic listing views and contact-click
analytics.

**Admin** - Approve/reject first listings. - Manage users and
organisations. - Manage regions/towns/suburbs. - Handle reports. -
Suspend listings/accounts. - Basic subscription entitlement override.

**Technical** - PostgreSQL. - PostGIS location field and radius query. -
Object storage. - Backups. - Monitoring. - Rate limiting. - Automated
tests and deployment pipeline.

### Explicitly defer

Do not build these before the marketplace works: - Native Android/iOS
apps. - AI property valuation. - AI chatbot. - Automated mortgage
applications. - Escrow or property payments. - Full CRM/commission
ledger. - Proprietary 3D/VR engine. - Complex construction project
management. - Multi-country support. - Microservices. - Advanced
recommendation engine. - Automated social posting.

------------------------------------------------------------------------

## 20. Phased roadmap

The timeline is a planning estimate for a solo developer or very small
team. It assumes focused work and may change after technical discovery.

### Phase 0 --- Validation (1--2 weeks)

Deliverables: - Interview 10--15 builders/developers. - Interview 5--10
estate agents/landlords. - Interview 10 potential buyers/tenants. - Show
a clickable concept. - Test pricing with real decision-makers. - Secure
at least 3 pilot providers willing to publish real inventory. - Obtain
written permission to use listing photos and details. - Confirm legal
and payment-provider questions.

Exit criteria: - Evidence of a recurring pain. - At least three
committed pilot providers. - Agreement on the first customer segment. -
No unresolved legal blocker to the proposed operating model.

### Phase 1 --- Foundation (1--2 weeks)

-   Repository and deployment setup.
-   Database schema and migrations.
-   Authentication.
-   Organisation and membership model.
-   Location hierarchy and seed data.
-   Design system.
-   CI checks and backups.

### Phase 2 --- Marketplace MVP (2--4 weeks)

-   Homepage.
-   Search/filter.
-   Listing detail.
-   Provider profile.
-   Image upload and optimisation.
-   Town search.
-   PostGIS radius search.
-   SEO pages and sitemap.

### Phase 3 --- Business workspace (2--3 weeks)

-   Listing wizard.
-   Dashboard.
-   Enquiry inbox.
-   Basic analytics.
-   Admin moderation.
-   Listing expiry and reconfirmation.

### Phase 4 --- Paid plans and branded pages (1--3 weeks)

-   Entitlement engine.
-   Subscription records.
-   Manual billing workflow or payment integration.
-   Branded mini-sites.
-   Custom domain verification if included in launch scope.

### Phase 5 --- Pilot and launch (2--4 weeks)

-   Onboard pilot businesses.
-   Populate real inventory.
-   Test mobile performance.
-   Test search relevance.
-   Run security review.
-   Fix critical defects.
-   Publish support and moderation processes.
-   Launch public beta.

### Phase 6 --- Growth features

-   Video upload/transcoding.
-   360° tours.
-   Saved searches and alerts.
-   Featured listings.
-   Builder quote requests.
-   Bulk listing import.
-   Agency feeds.
-   Reviews with moderation.
-   Native app only if justified by usage.

------------------------------------------------------------------------

## 21. Launch and customer acquisition

### 21.1 Supply-first launch

The marketplace needs genuine inventory before broad consumer
advertising.

First target: - 5--10 construction companies/developers. - 5--10 estate
agencies or independent practitioners. - 5 private landlords/sellers
where appropriate.

Aim for 50--100 complete, authorised listings as an initial catalogue
target. This is a target, not a claim about current inventory.

Offer pilot providers: - Free onboarding. - Listing import assistance. -
Discounted first 3 months in exchange for structured feedback. - A
branded profile. - Basic performance report.

Do not promise guaranteed leads or sales.

### 21.2 National rollout

After the pilot: - Build region-specific provider outreach lists. -
Recruit a local champion or referral partner in key towns. - Use
construction associations, business directories and public business
contacts for outreach. - Attend property/construction events where
cost-effective. - Publish practical guides for buyers and builders. -
Use social media to distribute real property/project pages. - Encourage
providers to share their listing links.

### 21.3 Content strategy

Create useful, factual content: - "New houses in \[town\]". - "Builders
serving \[town\]". - "What to check before renting a house in
Namibia". - "Questions to ask before hiring a contractor". - "How to
compare house plans and specifications". - "New development in
\[town\]". - "Property listing checklist for sellers".

Do not publish unsupported property market statistics or legal advice as
fact.

### 21.4 Sales pitch

Core message to builders:

> Put your completed houses and construction projects in one
> professional place. Show photos, plans and walkthrough videos, receive
> enquiries and share your company page with customers---without paying
> for a costly custom website first.

Core message to agents:

> Manage your listings, showcase your agency and receive enquiries
> through a simple Namibian property platform with transparent,
> affordable plans.

------------------------------------------------------------------------

## 22. Key performance indicators

### Marketplace liquidity

-   Active listings.
-   Listings by region/town.
-   Percentage with complete photos and specifications.
-   Listings reconfirmed within the freshness window.
-   Search-to-detail click-through rate.
-   Search sessions with zero results.

### Buyer engagement

-   Unique searchers.
-   Property detail views.
-   Favourites.
-   Enquiry conversion rate.
-   WhatsApp/phone click rate.
-   Saved search activation.

### Provider value

-   Active paying providers.
-   Enquiries per provider.
-   Cost per enquiry where advertising spend is known.
-   Provider retention.
-   Listing update frequency.
-   Time to publish a listing.

### Business health

-   Monthly recurring revenue (MRR).
-   Annual recurring revenue (ARR).
-   Average revenue per account.
-   Monthly churn.
-   Payment failure rate.
-   Gross margin.
-   CAC payback.
-   Support cost per provider.

### Trust and quality

-   Reported listings per 1,000 active listings.
-   Confirmed scam rate.
-   Median moderation time.
-   Duplicate listing rate.
-   Stale listing rate.
-   Verification completion rate.

Do not optimise for page views alone. The central value metric is
**qualified enquiries delivered to active providers**.

------------------------------------------------------------------------

## 23. Financial planning model

Use a conservative operating model until actual costs are known.

Illustrative subscription revenue at a blended N\$199/month:

    Paying providers   Monthly recurring revenue
  ------------------ ---------------------------
                  10                    N\$1,990
                  25                    N\$4,975
                  50                    N\$9,950
                 100                   N\$19,900
                 250                   N\$49,750
                 500                   N\$99,500

This is gross recurring revenue before payment fees, VAT/tax, hosting,
media storage, support, marketing and other expenses. It is not a
forecast.

Maintain a monthly cash-flow sheet with: - Revenue by plan. - Failed and
overdue payments. - Hosting/database. - Storage/CDN/video processing. -
Domain/email services. - Payment fees. - Marketing. -
Contractors/support. - Tax/accounting/legal. - Refunds and chargebacks.

Set a spending ceiling before launch. Avoid expensive annual
infrastructure contracts until usage is understood.

------------------------------------------------------------------------

## 24. Testing and release criteria

### Functional tests

-   User registration and login.
-   Organisation creation and invitations.
-   Role and permission checks.
-   Listing draft/publish/edit/archive.
-   Photo upload and deletion.
-   Enquiry submission and notification.
-   Plan limits.
-   Subscription downgrade.
-   Listing expiry and renewal.
-   Custom domain ownership verification.
-   Admin moderation and audit trail.

### Search tests

-   Exact town.
-   Suburb.
-   Region.
-   Radius at multiple distances.
-   No-coordinate listing.
-   Private location.
-   Empty results.
-   Combined price/type/bedroom filters.
-   Sorting by distance and date.
-   Map/list consistency.

### Security tests

-   Cross-tenant access attempts.
-   Upload abuse.
-   Rate limits.
-   Webhook signature validation.
-   Session expiry.
-   Admin MFA.
-   Stored and reflected XSS.
-   SQL injection.
-   Sensitive data in logs.
-   Backup restoration.

### Release gates

Do not launch paid plans until: - Users cannot access another
organisation's private data. - Listing ownership and authority workflows
exist. - Payment status is auditable. - Backups can be restored. -
Moderation and support channels work. - Terms, privacy notice and
cancellation policy are published. - Critical mobile flows work on real
Android devices.

------------------------------------------------------------------------

## 25. Repository and implementation structure

Suggested monorepo structure:

``` text
nambuild/
├── apps/
│   └── web/
│       ├── app/
│       │   ├── (public)/
│       │   ├── (auth)/
│       │   ├── dashboard/
│       │   ├── admin/
│       │   └── api/
│       ├── components/
│       ├── features/
│       │   ├── auth/
│       │   ├── organisations/
│       │   ├── locations/
│       │   ├── listings/
│       │   ├── projects/
│       │   ├── search/
│       │   ├── leads/
│       │   ├── billing/
│       │   ├── media/
│       │   └── moderation/
│       └── lib/
├── packages/
│   ├── database/
│   ├── validation/
│   ├── shared-types/
│   ├── ui/
│   └── config/
├── workers/
│   └── media/
├── docs/
│   ├── architecture/
│   ├── product/
│   ├── operations/
│   └── legal-review/
├── scripts/
├── tests/
├── .env.example
├── package.json
└── README.md
```

Use a single repository initially. Keep secrets out of `.env.example`;
include placeholder names only.

### Engineering conventions

-   TypeScript strict mode.
-   ESLint and formatter.
-   Database migrations committed to Git.
-   Zod schemas at API boundaries.
-   Explicit service functions for business logic.
-   No business logic hidden only in UI components.
-   Tests for permissions and subscription entitlements.
-   Structured logs with sensitive values redacted.
-   Feature flags for incomplete capabilities.
-   Pull requests or small reviewable commits.
-   Document deployment and rollback steps.

------------------------------------------------------------------------

## 26. Implementation order: first 20 engineering tickets

1.  Create repository, CI and deployment environments.
2.  Configure PostgreSQL and PostGIS.
3.  Implement migrations and database access.
4.  Implement authentication.
5.  Implement users, organisations and memberships.
6.  Implement role-based permissions and tenant isolation.
7.  Create region/town/suburb location tables.
8.  Seed and verify Namibia's location directory.
9.  Create listing schema and status lifecycle.
10. Build listing creation wizard.
11. Implement media upload and image processing.
12. Build public listing detail pages.
13. Build provider profiles.
14. Build town and region search.
15. Implement PostGIS radius search.
16. Build filters, sorting and map/list interface.
17. Implement enquiry capture and notifications.
18. Build moderation and report workflows.
19. Add basic analytics and listing freshness.
20. Add plan entitlements and billing workflow.

Do not start custom-domain automation, advanced 360° tours or AI
features before these core tickets are stable.

------------------------------------------------------------------------

## 27. Key product decisions to freeze

  -----------------------------------------------------------------------
  Decision                            Recommendation
  ----------------------------------- -----------------------------------
  National coverage                   All 14 regions supported from the
                                      start

  Launch acquisition                  Start with a small pilot cohort
                                      while the product is nationally
                                      available

  Primary product                     Public marketplace + provider
                                      dashboard

  Business model                      Hybrid subscriptions + optional
                                      custom websites

  Primary language                    TypeScript

  Framework                           Next.js

  Database                            PostgreSQL + PostGIS

  Architecture                        Modular monolith

  Search                              PostgreSQL initially, geospatial
                                      via PostGIS

  Maps                                MapLibre + contracted tile provider

  Mobile strategy                     Responsive web first

  Walkthrough                         Ordinary video first, 360° later

  AI                                  Defer until core workflows work

  Payments                            Verify Namibian provider support;
                                      manual invoicing fallback

  Trust                               Manual first-listing review,
                                      risk-based checks and freshness
                                      controls

  Pricing                             Test proposed N\$99--N\$599 tiers
                                      with real providers
  -----------------------------------------------------------------------

------------------------------------------------------------------------

## 28. Risks and mitigations

  -----------------------------------------------------------------------
  Risk                                Mitigation
  ----------------------------------- -----------------------------------
  Marketplace launches with too few   Secure pilot inventory before
  listings                            public marketing

  Competitors reduce prices           Compete on construction workflows,
                                      service, trust and enquiry value

  Providers do not renew              Show measurable leads and make
                                      listing updates easy

  Fake listings damage trust          Review, verification, reporting and
                                      expiry

  Video storage becomes expensive     Quotas, compression, transcoding
                                      and lifecycle policies

  Poor rural connectivity             Low-bandwidth design and deferred
                                      uploads

  Location data is inaccurate         Admin-editable hierarchy, aliases
                                      and geocoding review

  Legal role is misunderstood         Obtain Namibian legal advice before
                                      operating as an intermediary

  Payment provider does not support   Manual invoice workflow at first
  recurring N\$ billing               

  One developer becomes a bottleneck  Modular architecture, tests and
                                      written operational runbooks

  Custom sites create maintenance     Generate sites from the same data
  burden                              and restrict bespoke work to paid
                                      scope
  -----------------------------------------------------------------------

------------------------------------------------------------------------

## 29. Immediate action plan

Before writing the full application, complete these actions:

### Business validation

-   [ ] Choose a final brand only after name/domain checks.
-   [ ] Interview at least 10 builders/developers.
-   [ ] Interview at least 5 agents/landlords.
-   [ ] Interview at least 10 prospective buyers/tenants.
-   [ ] Test the proposed prices.
-   [ ] Secure three or more pilot providers.
-   [ ] Obtain written permission for sample property content.
-   [ ] Confirm legal position with Namibian counsel.
-   [ ] Check payment provider eligibility and fees.

### Product preparation

-   [ ] Confirm the first-release scope.
-   [ ] Create page wireframes.
-   [ ] Create the database schema.
-   [ ] Validate the national town/suburb dataset.
-   [ ] Decide hosting and storage after cost comparison.
-   [ ] Define plan entitlements.
-   [ ] Define moderation and listing freshness policy.

### First release target

A user can choose a town or radius, find a property, view its details,
contact the provider, and a provider can sign in, publish a listing and
manage enquiries. The administrator can review listings and remove
suspicious content.

That is the first product. Everything else is an enhancement.

------------------------------------------------------------------------

## 30. Research sources

Sources checked for this blueprint on 3 December 2026. Competitor pages
and prices are dynamic; re-check them before using them in public
marketing.

1.  **MyProperty Namibia --- Advertise:**
    https://www.myproperty.com.na/en-na/advertise\
    Public advertised N\$500 / N\$850 monthly options and agent profile
    website features.

2.  **PropFlow / 4u2c.estate --- Advertise:**
    https://www.4u2c.estate/advertise\
    Portal Lite and full platform prices, listing limits and mini-site
    features.

3.  **NamTracks --- For estate agents:** https://namtracks.com/agents/\
    Free, N\$299 and N\$699 advertised agent plans.

4.  **RealEstate.co.na --- About:**
    https://www.realestate.co.na/about-us/\
    Portal positioning, sale/rent coverage and user types.

5.  **RealEstate.co.na --- Marketplace:** https://www.realestate.co.na/\
    Public listing discovery and location coverage.

6.  **PropertyNews.com.na --- Properties:**
    https://propertynews.com.na/properties/\
    Property categories and listing presentation.

7.  **Unqo Properties --- Agents:** https://unqoproperties.com/agents\
    Agent verification and advertised subscription structure.

8.  **Namibia Statistics Agency --- 2023 Census:**
    https://nsa.org.na/census/2023\
    Population, households and regional population data.

9.  **Namibia Statistics Agency --- Main census portal:**
    https://nsa.org.na/census\
    Census publications and methodology.

10. **NamibLII --- Property Practitioners Act 11 of 2024:**
    https://namiblii.org/akn/na/act/2024/11/eng%402024-11-11\
    Current status shown as uncommenced in the version reviewed; verify
    current Gazette status before launch.

11. **NamibLII --- Electronic Transactions Act 2019:**
    https://namiblii.org/en/akn/na/act/2019/4/eng%402019-11-29\
    Act status and commenced provisions.

12. **NamibLII --- Government Notice 182 of 2026:**
    https://namiblii.org/en/akn/na/act/gn/2026/182/eng%402026-06-15\
    Commencement of section 20 and Chapter 5 from 15 June 2026.

13. **Namibia MTEF 2026/27--2028/29:** https://mfpe.gov.na/\
    Government material containing ICT coverage indicators; check the
    relevant published MTEF document.

14. **OpenStreetMap Tile Usage Policy:**
    https://operations.osmfoundation.org/policies/tiles/\
    Important before using public OSM tile infrastructure in a
    commercial product.

15. **PostGIS Documentation:** https://postgis.net/documentation/\
    Geospatial database implementation reference.

16. **MapLibre GL JS Documentation:**
    https://maplibre.org/maplibre-gl-js/docs/\
    Map rendering implementation reference.

17. **Next.js Documentation:** https://nextjs.org/docs\
    Web application framework reference.

18. **PostgreSQL Documentation:** https://www.postgresql.org/docs/\
    Database implementation reference.

------------------------------------------------------------------------

## Final recommendation

Build a **nationally available, construction-aware property
marketplace**, not a custom website agency disguised as a portal.

Use TypeScript, Next.js, PostgreSQL and PostGIS. Launch with a strong
listing workflow, town/radius search, company portfolios, enquiry
capture and moderation. Keep branded mini-sites connected to the same
listing database. Charge less than the higher-priced competitor tiers,
but do not compete only on price.

Your first commercial milestone is not 10,000 visitors. It is **three to
ten businesses paying for a product that reliably generates and manages
real enquiries**.

The platform should earn the right to become Namibia's trusted property
discovery network through accurate listings, useful search, provider
value and consistent customer support.
