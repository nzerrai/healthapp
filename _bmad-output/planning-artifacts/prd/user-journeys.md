# User Journeys

## Journey 1: Sophie – De l'Épuisement à la Confiance Professionnelle

**🎬 Opening Scene: Le Jeudi Soir de Trop**

Sophie Mercier, nutritionniste libérale, ferme son laptop à 22h30 après 14h de travail. Elle vient de passer 2h30 à préparer le plan alimentaire d'une seule cliente (diabète type 2 + carence fer). Entre Ciqual pour les aliments français, USDA pour les compléments, et 3 sites botaniques pour les alternatives naturelles, elle a ouvert 47 onglets Chrome. Son mari lui demande si "ça valait vraiment le coup de devenir libérale". Sophie doute.

**Pain actuel :**
- Perd 2-3h/jour à croiser manuellement bases de données
- Syndrome de l'imposteur : "Et si je me trompe sur ces valeurs nutritionnelles ?"
- Impossible de citer sources fiables dans ses recommandations
- 0 temps pour accompagnement humain réel avec clients

**📈 Rising Action: La Découverte**

**Semaine 1 - Premier Contact :**
Un collègue chercheur (Dr. Karim) lui parle de healthapp lors d'un séminaire nutrition. "Tu peux comparer ortie vs épinards en 30 secondes, toutes sources agrégées." Sophie est sceptique mais teste.

**Semaine 2 - Premier "Aha!" :**
Sophie cherche "aliments riches en fer biodisponible". healthapp affiche instantanément :
- Comparaison side-by-side 4 aliments (ortie, foie, lentilles, épinards)
- 6 sources agrégées avec data lineage (Ciqual, USDA, etc.)
- Alerte divergence visible : "⚠️ Ortie : Ciqual 4.1mg vs USDA 2.7mg - 52% divergence"
- Citation Mode disponible pour rapport client

Temps écoulé : **28 secondes**. Avant : 2 heures minimum.

**Semaine 3 - Transformation du Workflow :**
Sophie réorganise ses consultations :
- 15 min recherche healthapp (vs 2-3h avant)
- 45 min accompagnement client réel
- Export PDF avec citations académiques (Citation Mode) pour crédibilité

**🔥 Climax: Le Moment de Vérité**

**Mois 3 - Consultation Décisive :**
Une cliente sceptique (Michèle) demande : "Pourquoi l'ortie plutôt que les épinards ? Mes grand-parents disaient le contraire."

Sophie ouvre healthapp live devant elle :
1. Compare ortie vs épinards (tableau side-by-side, 20 nutriments)
2. Montre divergence Ciqual vs USDA avec méthodologies
3. Génère citation académique APA instantanée
4. Explique : "Voici 6 sources gouvernementales concordantes. Pas mon opinion, la science."

Michèle, impressionnée : "Je n'ai jamais vu un pro aussi rigoureux. Vous avez gagné ma confiance."

**✅ Resolution: La Nouvelle Réalité**

**Mois 6 - Sophie Transformée :**
- **Temps recherche** : 15min/jour (vs 2-3h avant) → +2h/jour libérées
- **Confiance** : 9/10 (vs 6/10 avant) → Termine consultations sans doute résiduel
- **Crédibilité** : Citations académiques dans tous ses rapports → 3 nouveaux clients par recommandation
- **Équilibre vie** : Termine à 19h (vs 22h30 avant) → Redécouvre sa famille

Sophie à son mari : "Devenir libérale, meilleure décision de ma vie. Maintenant j'ai l'outil qui me permet d'être la pro que je voulais être."

**💡 Journey Requirements Revealed:**
- **UC-006**: Comparaison side-by-side multi-aliments
- **UC-010**: Affichage divergences avec alertes visuelles
- **Innovation #100**: Citation Mode (APA, IEEE, Vancouver)
- **UC-027**: Export PDF/CSV pour rapports clients
- **Performance**: <500ms response time (sinon consultation ralentie)
- **Data Quality**: Confidence score par source visible (Ciqual 90, USDA 85, etc.)

---

## Journey 2: Dr. Karim – Du Doute Académique à la Publication Nature

**🎬 Opening Scene: La Revue de Littérature Impossible**

Dr. Karim Benali, chercheur INRAE, prépare son étude sur phytochimiques anti-inflammatoires dans légumes verts. Il a besoin de croiser données nutritionnelles (Ciqual, USDA) avec composés bioactifs (Duke's Phytochemical Database). Après 1 semaine de collecte manuelle, il a 47 fichiers Excel contradictoires. Son directeur de thèse lui demande : "Tu es sûr de tes sources ? Cette divergence 52% sur le fer de l'ortie, tu l'expliques comment ?" Dr. Karim ne peut pas répondre. Il envisage de restreindre son étude à une seule source (Ciqual) par sécurité, même si ça biaise géographiquement.

**Pain actuel :**
- 1 semaine/étude perdue à agréger données manuellement
- Impossible de comparer méthodologies de mesure entre sources
- Données phytochimiques dispersées (Duke's obsolète, USDA incomplet)
- Risque rejet publication Nature si sources pas rigoureuses

**📈 Rising Action: La Validation Scientifique**

**Semaine 1 - Découverte Prudente :**
Collègue Sophie (nutritionniste) lui parle de healthapp. Dr. Karim, académique rigoureux, est sceptique : "Encore un agrégateur opaque qui mélange crowdsourcing et données officielles ?"

**Semaine 2 - Test de Rigueur :**
Dr. Karim teste healthapp avec son cas difficile : ortie (divergence fer 52%).
- **UC-023 (Data Lineage)** : Chaque valeur montre source exacte + méthodologie de mesure + date extraction
- **UC-003 (Recherche Phytochimiques)** : Accès direct composés bioactifs (quercétine, lutéine) via Duke's
- **UC-010 (Divergence)** : healthapp FLAG automatiquement la divergence 52% avec explication méthodologique

Dr. Karim vérifie manuellement : tout est exact. "C'est un outil académique rigoureux, pas un jouet grand public."

**Semaine 4 - Intégration Workflow Recherche :**
Dr. Karim réorganise sa méthodologie étude :
1. Extraction données nutritionnelles via healthapp (2h vs 1 semaine avant)
2. Focus temps sur analyse statistique (sa vraie expertise)
3. Citations académiques auto-générées (Innovation #100) pour bibliographie

**🔥 Climax: La Revue par les Pairs**

**Mois 4 - Soumission Article Nature :**
Dr. Karim soumet son article : "Anti-inflammatory phytochemicals in green vegetables: A multi-source meta-analysis". Revue par les pairs demande : "Comment justifiez-vous l'agrégation de 6 sources hétérogènes ?"

Dr. Karim répond avec confiance :
- Méthodologie section cite healthapp avec data lineage complet
- Annexe inclut tableau divergences détectées (UC-010) avec résolutions
- Bibliographie inclut 6 sources officielles (Ciqual, USDA, CNF, CoFID, PFAF, Duke's) générées via Citation Mode
- Reviewers valident : "Méthodologie exemplaire, niveau de rigueur rarement vu"

**Article accepté dans Nature Scientific Reports.** Premier article académique citant healthapp.

**✅ Resolution: Le Nouveau Standard**

**Mois 6 - Dr. Karim Leader d'Opinion :**
- **Publications** : 1 article Nature publié, 2 autres en préparation utilisant healthapp
- **Temps recherche** : 2h collecte données (vs 1 semaine avant) → Focus sur analyse
- **Crédibilité** : Collègues lui demandent "Comment tu fais pour agréger autant de sources ?"
- **Rayonnement** : Invité séminaire INRAE pour présenter méthodologie multi-sources

Dr. Karim à son équipe : "healthapp change la game en recherche nutritionnelle. On peut enfin faire des méta-analyses multi-sources rigoureuses sans y passer 6 mois."

**💡 Journey Requirements Revealed:**
- **UC-003**: Recherche phytochimiques avancée (quercétine, lutéine, anthocyanes)
- **UC-023**: Data Lineage complet (source, méthodologie, date, confidence score)
- **Innovation #100**: Citation Mode académique (APA, IEEE, Vancouver)
- **UC-026**: Agrégation multi-sources avec traçabilité
- **UC-027**: Export CSV pour analyse statistique R/Python
- **API Endpoint**: `/api/v1/conflicts?food_code=X` pour audit divergences
- **Data Quality**: Méthodologie de mesure par source explicite (ex: "USDA: HPLC chromatography 2024")

---

## Journey 3: Nouredine – Du Chercheur Frustré à l'Utilisateur Autonome

**🎬 Opening Scene: Le Dimanche Soir de Recherche Obsessive**

Nouredine, 45 ans, tech-savvy passionné nutrition, passe son dimanche soir à croiser manuellement 4 onglets : Ciqual (ortie nutrition), PFAF (plantes médicinales), Duke's (phytochimiques), et un forum Reddit obscur. Il veut optimiser sa recette "smoothie fer + vitamine C" pour maximiser absorption. Après 3h de recherche, il a des valeurs contradictoires, 0 certitude, et sa femme lui dit : "Tu perds ton temps sur ces sites, prends juste un complément fer comme tout le monde."

Nouredine est frustré : "Les apps nutrition grand public (MyFitnessPal) sont simplistes, les bases officielles sont dispersées, et personne n'agrège données botaniques + nutritionnelles."

**Pain actuel :**
- Apps nutrition simplistes (comptage calories, 0 données botaniques)
- Doit croiser manuellement Ciqual + PFAF + Duke's pour ortie/pissenlit
- Aucun outil pour tester hypothèses nutritionnelles (ex: fer + vit C)
- Frustration constante : données contradictoires sans explication

**📈 Rising Action: La Construction de l'Outil Rêvé**

**Semaine 1 - Épiphanie Tech :**
Nouredine réalise : "Je suis dev, je peux construire l'outil que je cherche." Il brainstorme healthapp pendant 2 jours (architecture Spring Boot, PostgreSQL, 6 sources, détection conflits).

**Mois 1-3 - Développement MVP :**
Nouredine développe healthapp en mode "scratching my own itch" :
1. Backend Spring Batch pour extraction 6 sources
2. Frontend React avec 4 modes (Comparison, Opposition, Combination, Synergies)
3. UC-014 (Calculateur Recette) : Son use case personnel #1

**Mois 3 - Premier Usage Réel :**
Nouredine teste son smoothie fer optimisé :
- **UC-001 (Recherche)** : Cherche "ortie, kiwi, poivron rouge"
- **UC-014 (Calculateur)** : Combine 50g ortie + 1 kiwi + 100g poivron
- **Résultat** : Totaux nutritionnels instantanés → 4.8mg fer + 180mg vit C
- **UC-010 (Divergence)** : Alerte "ortie fer : divergence 52%" → Choisit Ciqual (90% confiance)

Temps écoulé : **2 minutes**. Avant : 3 heures de recherche frustrante.

**🔥 Climax: L'Aha Moment Personnel**

**Mois 4 - Le Test Décisif :**
Nouredine utilise healthapp quotidiennement depuis 4 semaines. Son smoothie est optimisé scientifiquement. Sa femme remarque : "Tu as plus d'énergie ces derniers temps, tu fais quoi de différent ?"

Nouredine réalise : **Son niveau fer sanguin (prise de sang récente) est passé de 11g/dL (limite basse) à 14g/dL (optimal)** en 3 mois grâce à nutrition optimisée via healthapp.

"Holy shit, ça marche vraiment. Je ne retournerai JAMAIS sur Ciqual/USDA manuellement."

**Moment de vérité** : Nouredine n'a pas ouvert Ciqual.anses.fr depuis 6 semaines. healthapp a **remplacé complètement** ses anciens workflows.

**✅ Resolution: Le Product-Market Fit Validé**

**Mois 6 - Nouredine Évangéliste :**
- **Usage** : 5x/semaine minimum (3x smoothies, 2x recettes dîner)
- **Optimisation** : Nutrition personnalisée basée sur données scientifiques rigoureuses
- **Validation santé** : Analyses sanguines optimales (fer, vitamines, minéraux)
- **Évangélisation** : Convainc 4 beta-testeurs (Sophie, Dr. Karim, Léa, Alex) d'essayer

Nouredine à sa femme : "Tu avais raison de me dire que je perdais mon temps avant. Maintenant j'ai l'outil qui transforme mon obsession nutrition en résultats concrets."

**💡 Journey Requirements Revealed:**
- **UC-001**: Recherche simple aliments avec autocomplétion
- **UC-014**: Calculateur recettes (ingrédients + quantités → totaux nutritionnels)
- **UC-010**: Affichage divergences pour décision éclairée (choisir Ciqual 90 vs USDA 85)
- **UC-029**: Gestion favoris (smoothie fer, recette curry lentilles, etc.)
- **UC-027**: Export CSV pour tracking long-terme (corrélation nutrition ↔ analyses sanguines)
- **Performance**: <2s load time frontend (usage quotidien = 0 tolérance lenteur)
- **Offline Mode** (nice-to-have Phase 2) : Accès favoris sans connexion

---

## Journey 4: Léa – De l'Étudiante Limitée à la Chercheuse Crédible

**🎬 Opening Scene: Le Mémoire Impossible**

Léa Dubois, 24 ans, Master 2 Nutrition Humaine à Paris-Saclay, pleure devant son laptop. Son mémoire "Biodisponibilité du fer dans légumes verts : comparaison multi-sources" nécessite de croiser Ciqual, USDA, CNF (Canada), CoFID (UK). Problème : elle a 0€ pour outils payants (Nutritionix Pro €99/mois), Duke's Phytochemical Database a une interface années 90 impossible, et son prof demande "comparaison méthodologies de mesure entre sources".

Léa calcule : 15 légumes × 4 sources × 20 nutriments = 1,200 valeurs à extraire manuellement. À 5 min/valeur = **100h de travail** pour dataset basique.

"Je vais devoir réduire mon mémoire à Ciqual uniquement. Mon prof va être déçu."

**Pain actuel :**
- Limitée aux bases gratuites (Ciqual OK, USDA complexe, Duke's difficile)
- Prof demande comparaison multi-sources → travail manuel énorme
- Budget étudiant : 0€ pour outils pro
- Impossible de citer méthodologies rigoureuses sans accès payant

**📈 Rising Action: L'Opportunité Académique**

**Semaine 1 - La Recommandation Providentielle :**
Léa assiste à un séminaire INRAE où Dr. Karim présente sa méta-analyse Nature utilisant healthapp. "Plateforme gratuite, 6 sources agrégées, citations académiques auto-générées."

Léa, sceptique : "Encore un truc 'gratuit' avec paywall caché après 10 requêtes ?"

**Semaine 2 - Le Test Décisif :**
Léa teste healthapp avec son mémoire :
- **UC-001 (Recherche)** : "légumes verts riches en fer" → 47 résultats (ortie, épinards, brocoli, etc.)
- **UC-006 (Comparaison)** : Side-by-side 4 légumes × 20 nutriments × 6 sources → Tableau complet en 12 secondes
- **UC-027 (Export CSV)** : Export données pour analyse statistique R
- **Innovation #100 (Citation Mode)** : Génère citations APA pour 6 sources officielles

Temps écoulé : **3 minutes**. Avant : 100h prévues.

Léa, incrédule : "C'est vraiment gratuit ? Pas de paywall ?"

**Semaine 4 - Transformation du Mémoire :**
Léa réécrit son plan de mémoire :
- **Avant** : "Comparaison Ciqual vs USDA" (2 sources, limitée)
- **Après** : "Méta-analyse multi-sources internationale" (6 sources, ambitieuse)

**🔥 Climax: La Soutenance de Mémoire**

**Mois 5 - Soutenance Devant Jury :**
Jury Master 2 évalue le mémoire de Léa. Un professeur, sceptique : "Vous citez 6 bases de données internationales. Comment une étudiante sans budget a-t-elle eu accès à ces ressources ?"

Léa présente sa méthodologie :
1. Démo live healthapp : recherche, comparaison side-by-side, divergences flaggées
2. Montre data lineage complet (source + méthodologie + date extraction)
3. Présente annexe : 30 pages de citations APA générées via Citation Mode
4. Radar charts visualisant cohérence multi-sources

Professeur, impressionné : "Niveau de rigueur digne d'un doctorant. Mention Très Bien."

Léa obtient **18/20** (vs 12-14/20 attendu avec Ciqual seul).

**✅ Resolution: Le Tremplin Académique**

**Mois 6 - Léa Recrutée en Doctorat :**
- **Résultat mémoire** : 18/20, Mention Très Bien, félicitations du jury
- **Opportunité doctorat** : Dr. Karim (INRAE) lui propose thèse sur phytochimiques anti-inflammatoires
- **Crédibilité** : "healthapp m'a permis d'avoir un niveau académique que je n'aurais jamais pu atteindre seule avec budget 0€"
- **Évangélisation** : Recommande healthapp à 15 camarades Master nutrition

Léa à Dr. Karim (futur directeur de thèse) : "Sans healthapp, mon mémoire aurait été médiocre. Maintenant je commence ma thèse avec des outils de chercheur pro."

**💡 Journey Requirements Revealed:**
- **UC-001**: Recherche gratuite sans paywall ni limitation requêtes
- **UC-006**: Comparaison side-by-side multi-aliments × multi-sources
- **UC-027**: Export CSV pour analyse statistique (R, Python, Excel)
- **UC-008**: Visualisation graphique (radar charts pour comparaisons visuelles)
- **Innovation #100**: Citation Mode (APA, IEEE, Vancouver) pour bibliographie académique
- **UC-023**: Data lineage complet pour méthodologie section mémoire
- **Onboarding**: Tutorial 5min guidé pour étudiants (navigation UC-001 → UC-006 → UC-027)

---

## Journey 5: Alex – De l'Intégration Fragile au API Platform Solide

**🎬 Opening Scene: Le Cauchemar de Maintenance API**

Alex Chen, 32 ans, développeur Full-Stack de "NutriTrack Pro" (app mobile nutrition, 10k utilisateurs), reçoit un email cauchemardesque à 2h du matin : "USDA API FORMAT CHANGED - 500 INTERNAL SERVER ERROR". Son backend Node.js plante, 10k utilisateurs voient "Nutrition data unavailable". Alex se réveille, déploie un hotfix en urgence à 4h, et réalise : **C'est la 3ème fois cette année qu'USDA casse son API sans prévenir.**

Alex calcule son temps de maintenance :
- USDA API : 2 semaines intégration initiale + 1 jour/mois maintenance breaking changes
- Scripts maison phytochimiques (Duke's CSV scraping) : 3 jours/mois maintenance quand format change
- Nutritionix API (backup) : €99/mois + rate limiting frustrant

"Je passe plus de temps à maintenir mes data pipelines qu'à développer de vraies features pour mes users."

**Pain actuel :**
- 3 intégrations fragiles (USDA, scripts maison, Nutritionix) = maintenance cauchemardesque
- Breaking changes sans warning → panic deployments 2h du matin
- Limité géographiquement (USDA = US foods uniquement, clients France/Canada frustrés)
- 0 accès données phytochimiques natives → feature requests clients ignorées depuis 2 ans

**📈 Rising Action: La Découverte API Unifiée**

**Semaine 1 - Découverte Developer Forum :**
Alex cherche "USDA API alternative" sur Reddit r/webdev. Un dev poste : "healthapp API : 6 sources unifiées, versioning v1/v2, OpenAPI spec complète, 0 breaking change depuis 6 mois."

Alex, sceptique : "Encore un side-project qui va disparaître dans 3 mois ?"

**Semaine 2 - POC Technique :**
Alex teste healthapp API un weekend :
- **Documentation OpenAPI 3.0** : Spec complète, exemples JavaScript/Python, Postman collection
- **Endpoint `/api/v1/foods?q=ortie`** : JSON structuré, 6 sources agrégées, data lineage inclus
- **Endpoint `/api/v1/foods/compare`** : Comparaison multi-aliments en 1 call API
- **Endpoint `/api/v1/phytochemicals`** : Enfin accès natif composés bioactifs (Duke's)
- **Performance** : 287ms average (vs USDA 650ms)
- **Versioning** : `/api/v1` stable, `/api/v2` beta documentée, backward compatibility garantie

Alex, impressionné : "C'est exactement l'API que j'aurais dû construire moi-même."

**Semaine 4 - Migration Progressive :**
Alex refactor NutriTrack Pro backend :
1. **Phase 1** : Ajoute healthapp API en fallback (si USDA fail)
2. **Phase 2** : Bascule trafic 50/50 USDA ↔ healthapp
3. **Phase 3** : 100% healthapp, retire USDA + scripts maison + Nutritionix

**🔥 Climax: Le Deploy Production Sans Stress**

**Mois 3 - Migration Complète Production :**
Alex déploie NutriTrack Pro v3.0 : 100% healthapp API, 0 fallback USDA.

**Avant (USDA + scripts maison) :**
- 3 intégrations fragiles
- 1 panic deploy/mois (breaking changes)
- Foods limités USA
- 0 données phytochimiques

**Après (healthapp API) :**
- 1 intégration stable
- 0 breaking change en 3 mois (versioning v1 backward compatible)
- Foods mondiaux (Ciqual France, CNF Canada, CoFID UK)
- Phytochimiques natifs → 2 nouvelles features débloquées (badge "Antioxidants Rich", "Iron Bioavailability Score")

**Monitoring 30 jours post-migration :**
- ✅ **Uptime** : 99.8% (vs 97.2% avant avec USDA failures)
- ✅ **Latency P95** : 320ms (vs 780ms avant)
- ✅ **User satisfaction** : +12% (foods internationaux + phytochimiques)
- ✅ **Developer happiness** : Alex dort ses nuits, 0 panic deploy

**✅ Resolution: Le Developer Experience Transformé**

**Mois 6 - Alex Advocate healthapp API :**
- **Production traffic** : 2,400 API calls/mois (≥500/semaine cible atteinte)
- **Features déblocées** : 2 nouvelles features impossibles avant (phytochimiques + comparaison multi-sources)
- **Maintenance time** : 2h/mois (vs 1 jour/mois avant) → 90% réduction
- **Testimonial Developer** : "healthapp API a sauvé NutriTrack Pro. Je recommande à tous les devs nutrition."

Alex poste sur r/webdev : "PSA: Si vous développez une app nutrition, arrêtez de souffrir avec USDA API. healthapp API change la game : 6 sources, versioning, OpenAPI spec, 0 breaking change. You're welcome."

**💡 Journey Requirements Revealed:**
- **API REST Endpoints** : `/api/v1/foods`, `/api/v1/foods/compare`, `/api/v1/recipes/calculate`, `/api/v1/phytochemicals`
- **Documentation** : OpenAPI 3.0 spec complète + exemples JavaScript/Python + Postman collection
- **Performance** : <500ms P95 response time (critical for app responsiveness)
- **Versioning** : `/api/v1` stable, `/api/v2` beta, backward compatibility garantie, changelog détaillé
- **Developer Experience** : <30min premier "Hello World" API call (quick-start tutorial)
- **API Uptime** : ≥99% (monitoring UptimeRobot public status page)
- **Rate Limiting** : Documentation claire (ex: 1,000 req/hour free tier, 10,000 req/hour paid tier Phase 2)
- **Error Handling** : HTTP status codes standards + error messages JSON structurés + retry logic documentation
- **API Analytics Dashboard** (Phase 2) : Quota usage, latency metrics, error rates pour développeurs

---

## Journey 6: Nouredine-Admin – De l'Extinction de Feu à l'Ops Serein

**🎬 Opening Scene: Le Lundi Matin de Panique**

Nouredine, en mode DevOps, ouvre son laptop lundi matin et voit 47 erreurs Slack : "SPRING BATCH JOB FAILED - PFAF SOURCE UNREACHABLE". L'extraction mensuelle automatique (release v2026.04) a échoué : PFAF (Plants for a Future) a changé son URL sans prévenir, Duke's Database retourne HTTP 503, et Ciqual a ajouté un champ JSON non documenté qui casse le parser.

Résultat : 4/6 sources extraites seulement (Ciqual, USDA, CNF, CoFID OK ; PFAF KO, Duke's KO).

Nouredine calcule l'impact :
- Dataset incomplet → Sophie et Dr. Karim vont avoir des données manquantes
- Correction manuelle urgente → annuler journée de dev prévue (feature Citation Mode)
- Stress : "Si ça arrive à chaque extraction mensuelle, je vais craquer"

**Pain actuel :**
- Sources externes changent formats/URLs sans warning
- Spring Batch jobs échouent silencieusement (découverte 24h après)
- Conflits multi-sources >10% non résolus s'accumulent (table `conflicts` explose)
- 0 monitoring proactif → découverte problèmes par beta-testeurs (embarrassant)

**📈 Rising Action: La Construction de l'Infrastructure Ops**

**Semaine 1 - Diagnostic Brutal :**
Nouredine inspecte les logs Spring Batch :
- **PFAF adapter** : URL changed `http://pfaf.org` → `https://pfaf.org` (HTTP → HTTPS redirect non géré)
- **Duke's adapter** : Rate limiting 429 (trop de requêtes rapides)
- **Ciqual adapter** : Nouveau champ JSON `nutritional_data.version` non parsé → NullPointerException

Nouredine réalise : **Il a sous-estimé la fragilité des sources externes.**

**Semaine 2-4 - Implémentation Stratégie Résilience :**

**1. Monitoring Proactif (UC-OPS-001) :**
- Script hebdomadaire vérifiant accessibilité 6 sources (HTTP status, format JSON)
- Alertes Slack avant extraction mensuelle si source down
- Dashboard `source-health.json` : dernière extraction réussie par source

**2. Adapter Versioning (UC-OPS-002) :**
- Maintien 2 versions par adapter (current + legacy) pour migration graduelle
- Exemple : `PFAFAdapterV2` (HTTPS) garde `PFAFAdapterV1` (HTTP) en fallback 3 mois

**3. Fallback Priority (UC-OPS-003) :**
- Si PFAF/Duke's échouent, extraction continue avec 4/6 sources minimum viable
- Priorité : Ciqual (90% confiance) + USDA (85%) = socle minimum

**4. Conflict Resolution Dashboard (UC-OPS-004) :**
- Interface admin pour investiguer conflits >10% non résolus
- Exemple : Ortie fer divergence 52% → Choisir manuellement Ciqual vs USDA avec justification

**🔥 Climax: L'Extraction Réussie Sans Intervention**

**Mois 3 - Extraction v2026.06 Automatique :**
1er juin, extraction mensuelle automatique se lance (cron Spring Batch).

**Monitoring real-time :**
- ✅ Ciqual : SUCCESS (15,234 foods extracted)
- ✅ USDA : SUCCESS (8,456 foods extracted)
- ✅ CNF : SUCCESS (4,123 foods extracted)
- ✅ CoFID : SUCCESS (3,892 foods extracted)
- ⚠️ PFAF : FALLBACK to V1 adapter (V2 failed, legacy worked)
- ✅ Duke's : SUCCESS with retry logic (initial 429, retry after 30s succeeded)

**Résultat :** 6/6 sources extraites. Nouredine n'a **rien eu à faire manuellement**. Il reçoit juste Slack notification : "✅ Extraction v2026.06 SUCCESS - 6/6 sources - Dataset updated (15,782 foods total)".

Nouredine, soulagé : "L'infrastructure Ops tient la route. Je peux me concentrer sur features au lieu d'éteindre des feux."

**✅ Resolution: Le Ops Automation Mature**

**Mois 6 - Nouredine Serein :**
- **Extractions réussies** : 3/3 releases consécutives sans échec (v2026.04, v2026.05, v2026.06)
- **Intervention manuelle** : 0h/mois (vs 1 jour/mois avant monitoring)
- **Uptime API** : 99.7% (vs 95% Mois 1 avant fallback strategy)
- **Conflits résolus** : <5% non résolus (dashboard admin permet investigation rapide)
- **Developer happiness** : Nouredine développe features sereinement, infrastructure robuste

Nouredine à Sophie (beta-testeur) : "Tu te souviens du bug données manquantes Mois 1 ? Maintenant l'infrastructure est solide. Tu peux compter sur healthapp pour tes consultations."

**💡 Journey Requirements Revealed:**
- **UC-OPS-001**: Monitoring proactif sources (script hebdomadaire + alertes Slack)
- **UC-OPS-002**: Adapter versioning (2 versions current + legacy, migration graduelle)
- **UC-OPS-003**: Fallback priority (4/6 sources minimum viable, Ciqual + USDA socle)
- **UC-OPS-004**: Conflict Resolution Dashboard (admin interface pour investiguer divergences >10%)
- **UC-OPS-005**: Source Health Dashboard (`source-health.json` : status, last_success, error_count)
- **Logging Infrastructure** : Spring Boot Actuator + logs JSON structurés + recherche Elasticsearch (Phase 2)
- **Alerting Strategy** : Slack webhooks (Mois 1), PagerDuty (Phase 2 si ouverture publique)
- **Retry Logic** : Exponential backoff pour rate limiting 429, timeout 30s max par source
- **Data Backup** : PostgreSQL snapshot quotidien (rollback si extraction corrompue)

---
