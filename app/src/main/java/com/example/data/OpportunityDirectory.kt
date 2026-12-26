package com.example.data

data class DirectoryLink(
    val id: String,
    val title: String,
    val organization: String,
    val region: String,
    val category: OpportunityCategory,
    val url: String,
    val notes: String = "",
    val isPriorityCountry: Boolean = false
)

data class TeflSiteAccount(
    val id: String,
    val name: String,
    val url: String,
    val modeLabel: String,
    val authHint: String,
    val region: String,
    val notes: String,
    val isFeatured: Boolean = false
)

/**
 * Curated directory of 120+ official, evergreen HTTPS links covering:
 * - MS / Master's Scholarships abroad worldwide
 * - Teaching, TEFL, ESL & Higher Education job boards + LinkedIn searches
 * - Call Center / Customer Support / BPO job boards + LinkedIn searches
 * - Human Resources (HR) & Recruitment job boards + LinkedIn searches
 */
object OpportunityDirectory {

    val allLinks: List<DirectoryLink> by lazy {
        scholarships + teachingBoards + callCenterBoards + hrBoards
    }

    val totalCount: Int get() = allLinks.size

    val teflGoogleReadySites: List<TeflSiteAccount> = listOf(
        TeflSiteAccount("site_teacher_record", "Teacher Record", "https://www.teacherrecord.com/", "Online & In-Person", "Google / Email Sign-In", "China / Asia / Global", "Free 120h TEFL cert, verified teacher profile, and online + abroad ESL jobs.", isFeatured = true),
        TeflSiteAccount("site_teach_away", "Teach Away", "https://www.teachaway.com/teach-abroad", "Online & In-Person", "Email / Portal Login", "UAE / China / Korea / Global", "Vetted international schools, Gulf placements & structured online roles."),
        TeflSiteAccount("site_tefl_com", "TEFL.com", "https://www.tefl.com/job-seeker/", "Online & In-Person", "Email / Portal Login", "UK / Asia / Global", "Long-running TEFL/TESOL job board operating since 1997."),
        TeflSiteAccount("site_esl_cafe", "Dave's ESL Cafe", "https://www.eslcafe.com/jobs/international", "In-Person & Online", "Direct Employer Apply", "China / Korea / Global", "Iconic international ESL board with direct school & hagwon listings."),
        TeflSiteAccount("site_preply", "Preply", "https://preply.com/en/teach", "Online", "Google Sign-In", "Global Remote", "Set your own hourly rate teaching English online; supports Google login."),
        TeflSiteAccount("site_italki", "Italki", "https://www.italki.com/en/teach", "Online", "Google Sign-In", "Global Remote", "Flexible freelance English teaching marketplace; supports Google login."),
        TeflSiteAccount("site_cambly", "Cambly", "https://www.cambly.com/en/tutors", "Online", "Google / Email Sign-In", "Global Remote", "Conversational English tutoring with open flexible schedules."),
        TeflSiteAccount("site_nativecamp", "NativeCamp", "https://nativecamp.net/", "Online", "Email / Portal Login", "Japan / Global Remote", "24/7 flexible online English lesson platform accepting global tutors."),
        TeflSiteAccount("site_engoo", "Engoo", "https://engoo.com/teachers", "Online", "Email / Portal Login", "Asia / Global Remote", "Structured 25-minute online ESL lessons with ready-made materials."),
        TeflSiteAccount("site_novakid", "Novakid", "https://www.novakidschool.com/", "Online", "Portal Application", "Europe / Global Remote", "Interactive online English classes for young learners."),
        TeflSiteAccount("site_serious_teachers", "SeriousTeachers", "https://www.seriousteachers.com/", "Online & In-Person", "Email / Portal Login", "Asia / Middle East / Global", "Direct ESL school vacancies for certified teachers worldwide."),
        TeflSiteAccount("site_eslbase", "ESLbase", "https://www.eslbase.com/jobs/", "In-Person & Online", "Direct Employer Apply", "Asia / Europe / Gulf", "Curated TEFL job board with school reviews and salary info."),
        TeflSiteAccount("site_tefl_org", "TEFL.org Jobs Centre", "https://www.tefl.org/", "Online & In-Person", "Email / Portal Login", "UK / Asia / Remote", "Accredited TEFL provider with global online & abroad job listings."),
        TeflSiteAccount("site_tes", "TES Jobs", "https://www.tes.com/jobs/", "In-Person & Online", "Email / Portal Login", "UK / UAE / Global", "British curriculum, IGCSE, and international school teaching jobs."),
        TeflSiteAccount("site_british_council", "British Council Careers", "https://careers.britishcouncil.org/", "In-Person & Online", "Portal Login", "Pakistan / UK / Global", "Official teaching & academic center roles across 100+ countries."),
        TeflSiteAccount("site_epik", "EPIK Korea", "https://www.epik.go.kr/", "In-Person", "Direct Portal Apply", "South Korea", "Official South Korea public school English teaching program."),
        TeflSiteAccount("site_echinacities", "eChinaCities Jobs", "https://jobs.echinacities.com/", "In-Person", "Email / Portal Login", "China", "English teaching & international school roles across China."),
        TeflSiteAccount("site_gooverseas", "GoOverseas Teach Abroad", "https://www.gooverseas.com/teach-abroad", "In-Person & Online", "Email / Google Sign-In", "Global", "Reviewed TEFL programs and verified school employers worldwide.")
    )

    private val scholarships: List<DirectoryLink> = listOf(
        // --- Global & Pakistan ---
        DirectoryLink("sch_01", "Fulbright Master's Program (USEFP Pakistan)", "USEFP / U.S. Dept. of State", "USA", OpportunityCategory.SCHOLARSHIP, "https://www.usefp.org/scholarships/fulbright-degree.cfm", "Fully funded MS/PhD for Pakistani citizens."),
        DirectoryLink("sch_02", "Fulbright Foreign Student Program", "U.S. Dept. of State", "USA", OpportunityCategory.SCHOLARSHIP, "https://foreign.fulbrightonline.org/", "Global fully funded graduate exchange."),
        DirectoryLink("sch_03", "HEC Overseas & Foreign Scholarships", "Higher Education Commission", "Pakistan / Global", OpportunityCategory.SCHOLARSHIP, "https://scholarship.hec.gov.pk/", "Official Pakistan HEC MS/PhD scholarship portal.", isPriorityCountry = true),
        DirectoryLink("sch_04", "HEC Scholarships Overview", "Higher Education Commission", "Pakistan / Global", OpportunityCategory.SCHOLARSHIP, "https://www.hec.gov.pk/english/scholarshipsgrants/Pages/default.aspx", "Current HEC national & international calls.", isPriorityCountry = true),
        DirectoryLink("sch_05", "Aga Khan Foundation ISP", "Aga Khan Foundation", "Global", OpportunityCategory.SCHOLARSHIP, "https://www.akdn.org/our-agencies/aga-khan-foundation/international-scholarship-programme", "Need-based Master's funding worldwide."),
        DirectoryLink("sch_06", "Joint Japan / World Bank Graduate Scholarship", "World Bank", "Global", OpportunityCategory.SCHOLARSHIP, "https://www.worldbank.org/en/programs/scholarships", "Fully funded MS for development fields."),
        DirectoryLink("sch_07", "ADB-Japan Scholarship Program", "Asian Development Bank", "Asia / Pacific", OpportunityCategory.SCHOLARSHIP, "https://www.adb.org/work-with-us/careers/japan-scholarship-program", "Master's across 29 partner universities."),
        DirectoryLink("sch_08", "Rotary Peace Fellowships", "Rotary International", "Global", OpportunityCategory.SCHOLARSHIP, "https://www.rotary.org/en/our-programs/peace-fellowships", "Fully funded Master's in peace & development."),
        DirectoryLink("sch_09", "OPEC Fund Scholarship Award", "OFID", "Global", OpportunityCategory.SCHOLARSHIP, "https://opecfund.org/what-we-offer/special-initiatives/scholarship-award", "Master's funding at any accredited university."),
        DirectoryLink("sch_10", "AAUW International Fellowships", "AAUW", "USA", OpportunityCategory.SCHOLARSHIP, "https://www.aauw.org/resources/programs/fellowships-grants/current-opportunities/international/", "Master's fellowships for women worldwide."),
        DirectoryLink("sch_11", "Islamic Development Bank Scholarships", "IsDB", "Global", OpportunityCategory.SCHOLARSHIP, "https://www.isdb.org/scholarships", "Fully funded MS in member countries."),

        // --- United Kingdom ---
        DirectoryLink("sch_12", "Chevening Scholarships", "UK FCDO", "UK", OpportunityCategory.SCHOLARSHIP, "https://www.chevening.org/scholarships/", "Fully funded 1-year Master's in the UK.", isPriorityCountry = true),
        DirectoryLink("sch_13", "Commonwealth Master's Scholarships", "CSC UK", "UK", OpportunityCategory.SCHOLARSHIP, "https://cscuk.fcdo.gov.uk/scholarships/commonwealth-masters-scholarships/", "Full tuition, airfare & living stipend in UK.", isPriorityCountry = true),
        DirectoryLink("sch_14", "Gates Cambridge Scholarship", "University of Cambridge", "UK", OpportunityCategory.SCHOLARSHIP, "https://www.gatescambridge.org/", "Full cost of postgraduate study at Cambridge.", isPriorityCountry = true),
        DirectoryLink("sch_15", "Clarendon Fund Scholarships", "University of Oxford", "UK", OpportunityCategory.SCHOLARSHIP, "https://www.ox.ac.uk/clarendon", "Merit-based full MS funding at Oxford.", isPriorityCountry = true),
        DirectoryLink("sch_16", "Rhodes Scholarships", "Rhodes Trust", "UK", OpportunityCategory.SCHOLARSHIP, "https://www.rhodeshouse.ox.ac.uk/scholarships/the-rhodes-scholarship/", "Full Oxford Master's including Pakistan constituency.", isPriorityCountry = true),
        DirectoryLink("sch_17", "GREAT Scholarships", "British Council", "UK", OpportunityCategory.SCHOLARSHIP, "https://study-uk.britishcouncil.org/scholarships-funding/great-scholarships", "£10,000+ tuition awards for UK Master's.", isPriorityCountry = true),
        DirectoryLink("sch_18", "Edinburgh Global Scholarships", "University of Edinburgh", "UK", OpportunityCategory.SCHOLARSHIP, "https://www.ed.ac.uk/student-funding/postgraduate/international", "Postgraduate international scholarships.", isPriorityCountry = true),
        DirectoryLink("sch_19", "Manchester Global Futures Scholarship", "University of Manchester", "UK", OpportunityCategory.SCHOLARSHIP, "https://www.manchester.ac.uk/study/masters/fees-and-funding/international-funding/", "Merit awards for international MS students.", isPriorityCountry = true),
        DirectoryLink("sch_20", "Imperial College Scholarships", "Imperial College London", "UK", OpportunityCategory.SCHOLARSHIP, "https://www.imperial.ac.uk/study/fees-and-funding/scholarships/", "Postgraduate scholarships search portal.", isPriorityCountry = true),
        DirectoryLink("sch_21", "UCL Graduate Scholarships", "University College London", "UK", OpportunityCategory.SCHOLARSHIP, "https://www.ucl.ac.uk/scholarships/", "Master's funding directory at UCL.", isPriorityCountry = true),

        // --- China ---
        DirectoryLink("sch_22", "Chinese Government Scholarship (CSC)", "CampusChina / CSC", "China", OpportunityCategory.SCHOLARSHIP, "https://www.campuschina.org/", "Official portal for fully funded MS in China.", isPriorityCountry = true),
        DirectoryLink("sch_23", "CSC Scholarship Information Portal", "China Scholarship Council", "China", OpportunityCategory.SCHOLARSHIP, "https://www.csc.edu.cn/", "Official CSC announcements & programs.", isPriorityCountry = true),
        DirectoryLink("sch_24", "Schwarzman Scholars", "Tsinghua University", "China", OpportunityCategory.SCHOLARSHIP, "https://www.schwarzmanscholars.org/", "Fully funded 1-year Master's in Beijing.", isPriorityCountry = true),
        DirectoryLink("sch_25", "Yenching Academy Fellowship", "Peking University", "China", OpportunityCategory.SCHOLARSHIP, "https://yenchingacademy.pku.edu.cn/", "Full Master's in China Studies at PKU.", isPriorityCountry = true),
        DirectoryLink("sch_26", "Tsinghua University Scholarships", "Tsinghua University", "China", OpportunityCategory.SCHOLARSHIP, "https://gradadmission.tsinghua.edu.cn/f/zsxx/index", "Graduate admission & scholarships.", isPriorityCountry = true),
        DirectoryLink("sch_27", "Peking University International Funding", "Peking University", "China", OpportunityCategory.SCHOLARSHIP, "https://www.isd.pku.edu.cn/", "PKU international Master's scholarships.", isPriorityCountry = true),
        DirectoryLink("sch_28", "ANSO Scholarship for Young Talents", "ANSO / CAS / USTC", "China", OpportunityCategory.SCHOLARSHIP, "http://www.anso.org.cn/programmes/talent/scholarship/", "Fully funded MS & PhD in China.", isPriorityCountry = true),
        DirectoryLink("sch_29", "Fudan University Graduate Scholarships", "Fudan University", "China", OpportunityCategory.SCHOLARSHIP, "https://iso.fudan.edu.cn/isoenglish/", "Shanghai international graduate funding.", isPriorityCountry = true),
        DirectoryLink("sch_30", "SJTU International Graduate Scholarships", "Shanghai Jiao Tong Univ.", "China", OpportunityCategory.SCHOLARSHIP, "https://isc.sjtu.edu.cn/", "CSC & university Master's funding.", isPriorityCountry = true),

        // --- South Korea ---
        DirectoryLink("sch_31", "Global Korea Scholarship (GKS / KGSP)", "NIIED Korea", "South Korea", OpportunityCategory.SCHOLARSHIP, "https://www.studyinkorea.go.kr/", "Fully funded MS in South Korea incl. Korean language year.", isPriorityCountry = true),
        DirectoryLink("sch_32", "KAIST International Graduate Scholarship", "KAIST", "South Korea", OpportunityCategory.SCHOLARSHIP, "https://admission.kaist.ac.kr/intl-graduate/", "Full tuition + monthly stipend for MS.", isPriorityCountry = true),
        DirectoryLink("sch_33", "Seoul National University (SNU) Scholarships", "SNU", "South Korea", OpportunityCategory.SCHOLARSHIP, "https://en.snu.ac.kr/admission/graduate/scholarships", "Global Scholarship & tuition waivers.", isPriorityCountry = true),
        DirectoryLink("sch_34", "POSTECH Graduate Scholarships", "POSTECH", "South Korea", OpportunityCategory.SCHOLARSHIP, "https://adm-g.postech.ac.kr/eng/", "Fully funded science/eng MS in Korea.", isPriorityCountry = true),
        DirectoryLink("sch_35", "Korea University Graduate Funding", "Korea University", "South Korea", OpportunityCategory.SCHOLARSHIP, "https://graduate2.korea.ac.kr/", "International graduate scholarships.", isPriorityCountry = true),
        DirectoryLink("sch_36", "Yonsei University Graduate Scholarships", "Yonsei University", "South Korea", OpportunityCategory.SCHOLARSHIP, "https://graduate.yonsei.ac.kr/graduate_en/", "Full & partial Master's awards in Seoul.", isPriorityCountry = true),

        // --- UAE & Gulf ---
        DirectoryLink("sch_37", "Khalifa University Graduate Scholarships", "Khalifa University", "UAE", OpportunityCategory.SCHOLARSHIP, "https://www.ku.ac.ae/scholarships-graduate", "Full tuition, housing & stipend in Abu Dhabi.", isPriorityCountry = true),
        DirectoryLink("sch_38", "MBZUAI Full Graduate Scholarship", "MBZUAI", "UAE", OpportunityCategory.SCHOLARSHIP, "https://mbzuai.ac.ae/study/admissions/", "Full MS funding in Abu Dhabi (AI/CS).", isPriorityCountry = true),
        DirectoryLink("sch_39", "UAE University Graduate Funding", "UAEU", "UAE", OpportunityCategory.SCHOLARSHIP, "https://www.uaeu.ac.ae/en/cgs/", "Master's fellowships & research stipends.", isPriorityCountry = true),
        DirectoryLink("sch_40", "American University of Sharjah Funding", "AUS", "UAE", OpportunityCategory.SCHOLARSHIP, "https://www.aus.edu/admissions/masters-degrees/graduate-assistantships-and-scholarships", "Graduate assistantships & tuition waivers.", isPriorityCountry = true),
        DirectoryLink("sch_41", "KAUST Fellowship", "KAUST", "Saudi Arabia", OpportunityCategory.SCHOLARSHIP, "https://admissions.kaust.edu.sa/", "Fully funded MS with housing & relocation."),
        DirectoryLink("sch_42", "KFUPM Graduate Scholarships", "KFUPM", "Saudi Arabia", OpportunityCategory.SCHOLARSHIP, "https://cgis.kfupm.edu.sa/", "Full MS tuition + stipend + housing."),
        DirectoryLink("sch_43", "HBKU Graduate Scholarships", "Hamad Bin Khalifa Univ.", "Qatar", OpportunityCategory.SCHOLARSHIP, "https://www.hbku.edu.qa/en/admissions", "Full funding across Master's colleges."),
        DirectoryLink("sch_44", "Qatar University Graduate Funding", "Qatar University", "Qatar", OpportunityCategory.SCHOLARSHIP, "https://www.qu.edu.qa/students/admission/scholarships", "Competitive graduate assistantships."),
        DirectoryLink("sch_45", "Study in Saudi Scholarship Portal", "Saudi MOE", "Saudi Arabia", OpportunityCategory.SCHOLARSHIP, "https://studyinsaudi.moe.gov.sa/", "Unified portal for Saudi university MS funding."),

        // --- Europe ---
        DirectoryLink("sch_46", "Erasmus Mundus Joint Masters Catalogue", "European Union EACEA", "Europe", OpportunityCategory.SCHOLARSHIP, "https://www.eacea.ec.europa.eu/scholarships/erasmus-mundus-catalogue_en", "Fully funded MS across 2–3 European countries."),
        DirectoryLink("sch_47", "DAAD Scholarships Database", "DAAD Germany", "Germany", OpportunityCategory.SCHOLARSHIP, "https://www2.daad.de/deutschland/stipendium/datenbank/en/21148-scholarship-database/", "Official searchable German MS scholarships."),
        DirectoryLink("sch_48", "Stipendium Hungaricum", "Tempus Public Foundation", "Hungary", OpportunityCategory.SCHOLARSHIP, "https://stipendiumhungaricum.hu/", "Fully funded MS (open to Pakistan via HEC)."),
        DirectoryLink("sch_49", "Stipendium Hungaricum Application Portal", "Tempus Public Foundation", "Hungary", OpportunityCategory.SCHOLARSHIP, "https://apply.stipendiumhungaricum.hu/", "Direct online application system."),
        DirectoryLink("sch_50", "Türkiye Bursları Scholarships", "YTB Turkey", "Turkey", OpportunityCategory.SCHOLARSHIP, "https://www.turkiyeburslari.gov.tr/", "Fully funded MS + Turkish language course."),
        DirectoryLink("sch_51", "Türkiye Bursları Application System", "YTB Turkey", "Turkey", OpportunityCategory.SCHOLARSHIP, "https://tbbs.turkiyeburslari.gov.tr/", "Direct online application portal."),
        DirectoryLink("sch_52", "Eiffel Excellence Scholarship", "Campus France", "France", OpportunityCategory.SCHOLARSHIP, "https://www.campusfrance.org/en/eiffel-scholarship-program-of-excellence", "Monthly allowance & perks for Master's in France."),
        DirectoryLink("sch_53", "Swiss Government Excellence Scholarships", "SERI / FCS", "Switzerland", OpportunityCategory.SCHOLARSHIP, "https://www.sbfi.admin.ch/sbfi/en/home/education/scholarships-and-grants/swiss-government-excellence-scholarships.html", "Research/Master's funding in Switzerland."),
        DirectoryLink("sch_54", "ETH Zurich Excellence Scholarship (ESOP)", "ETH Zurich", "Switzerland", OpportunityCategory.SCHOLARSHIP, "https://ethz.ch/students/en/studies/financial/scholarships/excellencescholarship.html", "Full tuition + living expenses for MS."),
        DirectoryLink("sch_55", "EPFL Master's Excellence Fellowships", "EPFL", "Switzerland", OpportunityCategory.SCHOLARSHIP, "https://www.epfl.ch/education/master/scholarships/", "Merit fellowships for MS students."),
        DirectoryLink("sch_56", "NL Scholarship (formerly Holland)", "Nuffic / Study in NL", "Netherlands", OpportunityCategory.SCHOLARSHIP, "https://www.studyinnl.org/finances/nl-scholarship", "€5,000+ award for non-EEA Master's students."),
        DirectoryLink("sch_57", "Swedish Institute Scholarships (SISGP)", "Swedish Institute", "Sweden", OpportunityCategory.SCHOLARSHIP, "https://si.se/en/apply/scholarships/swedish-institute-scholarships-for-global-professionals/", "Full tuition + SEK living stipend in Sweden."),
        DirectoryLink("sch_58", "VLIR-UOS Master's Scholarships", "VLIR-UOS", "Belgium", OpportunityCategory.SCHOLARSHIP, "https://www.vliruos.be/en/scholarships/6", "Fully funded English-taught MS in Flanders."),
        DirectoryLink("sch_59", "GOI-IES Scholarship", "Higher Education Authority", "Ireland", OpportunityCategory.SCHOLARSHIP, "https://hea.ie/policy/internationalisation/goi-ies/", "Full tuition fee waiver + €10,000 stipend."),
        DirectoryLink("sch_60", "Italian Government MAECI Grants", "Study in Italy", "Italy", OpportunityCategory.SCHOLARSHIP, "https://studyinitaly.esteri.it/", "Official MAECI Master's scholarships in Italy."),
        DirectoryLink("sch_61", "Study in Finland Scholarships", "Studyinfo.fi", "Finland", OpportunityCategory.SCHOLARSHIP, "https://www.studyinfinland.fi/scholarships", "Finnish university MS tuition waivers."),
        DirectoryLink("sch_62", "KU Leuven Master Mind Scholarship", "KU Leuven", "Belgium", OpportunityCategory.SCHOLARSHIP, "https://www.kuleuven.be/scholarships/", "Scholarship database for international MS."),
        DirectoryLink("sch_63", "Austrian Ernst Mach Grant", "OeAD Austria", "Austria", OpportunityCategory.SCHOLARSHIP, "https://grants.at/en/", "Searchable Austrian scholarship database."),
        DirectoryLink("sch_64", "Poland Banach NAWA Scholarship", "NAWA Poland", "Poland", OpportunityCategory.SCHOLARSHIP, "https://nawa.gov.pl/en/students/foreign-students", "Full MS tuition + monthly stipend in Poland."),
        DirectoryLink("sch_65", "Czech Government Scholarships", "MŠMT Czechia", "Czech Republic", OpportunityCategory.SCHOLARSHIP, "https://msmt.gov.cz/eu-and-international-affairs/government-scholarships-developing-countries", "Fully funded MS for developing countries."),

        // --- Japan, Australia, NZ, Canada & Asia ---
        DirectoryLink("sch_66", "MEXT Japanese Government Scholarship", "Study in Japan", "Japan", OpportunityCategory.SCHOLARSHIP, "https://www.studyinjapan.go.jp/en/planning/scholarship/", "Full tuition, airfare & monthly stipend."),
        DirectoryLink("sch_67", "Australia Awards Scholarships", "Australian DFAT", "Australia", OpportunityCategory.SCHOLARSHIP, "https://www.dfat.gov.au/people-to-people/australia-awards", "Fully funded MS in Australia."),
        DirectoryLink("sch_68", "Australia Awards Global Portal", "Australia Awards", "Australia", OpportunityCategory.SCHOLARSHIP, "https://australiaawards.com.au/", "Country-specific eligibility & opening dates."),
        DirectoryLink("sch_69", "Manaaki New Zealand Scholarships", "NZ MFAT", "New Zealand", OpportunityCategory.SCHOLARSHIP, "https://www.nzscholarships.govt.nz/", "Fully funded Master's in New Zealand."),
        DirectoryLink("sch_70", "SINGA Graduate Award", "A*STAR Singapore", "Singapore", OpportunityCategory.SCHOLARSHIP, "https://www.a-star.edu.sg/Scholarships/for-graduate-studies/singapore-international-graduate-award-singa", "Full research funding in Singapore."),
        DirectoryLink("sch_71", "TaiwanICDF International Scholarships", "TaiwanICDF", "Taiwan", OpportunityCategory.SCHOLARSHIP, "https://www.icdf.org.tw/wSite/np?ctNode=31561&mp=2", "Fully funded English-taught MS in Taiwan."),
        DirectoryLink("sch_72", "Hong Kong University Graduate Funding", "HKU", "Hong Kong", OpportunityCategory.SCHOLARSHIP, "https://gradsch.hku.hk/", "HKU postgraduate scholarships & fellowships."),
        DirectoryLink("sch_73", "University of Toronto International Awards", "U of T", "Canada", OpportunityCategory.SCHOLARSHIP, "https://www.sgs.utoronto.ca/awards-funding/", "Graduate scholarships & fellowships."),
        DirectoryLink("sch_74", "UBC Graduate Funding & Awards", "UBC", "Canada", OpportunityCategory.SCHOLARSHIP, "https://www.grad.ubc.ca/scholarships-awards-funding", "Searchable Master's scholarships in Canada."),
        DirectoryLink("sch_75", "Malaysia International Scholarship (MIS)", "MOHE Malaysia", "Malaysia", OpportunityCategory.SCHOLARSHIP, "https://biasiswa.mohe.gov.my/INTER/", "Official Malaysian government MS award.")
    )

    private val teachingBoards: List<DirectoryLink> = listOf(
        DirectoryLink("tch_01", "LinkedIn: English / TEFL Jobs (China)", "LinkedIn Jobs", "China", OpportunityCategory.TEACHING, "https://www.linkedin.com/jobs/search/?keywords=English%20Teacher%20TEFL&location=China", "Open live LinkedIn English teaching jobs in China.", isPriorityCountry = true),
        DirectoryLink("tch_02", "LinkedIn: English / TEFL Jobs (UAE)", "LinkedIn Jobs", "UAE", OpportunityCategory.TEACHING, "https://www.linkedin.com/jobs/search/?keywords=English%20Teacher&location=United%20Arab%20Emirates", "Open live LinkedIn English teaching jobs in UAE.", isPriorityCountry = true),
        DirectoryLink("tch_03", "LinkedIn: English / TEFL Jobs (South Korea)", "LinkedIn Jobs", "South Korea", OpportunityCategory.TEACHING, "https://www.linkedin.com/jobs/search/?keywords=English%20Teacher%20ESL&location=South%20Korea", "Open live LinkedIn English teaching jobs in Korea.", isPriorityCountry = true),
        DirectoryLink("tch_04", "LinkedIn: English / IGCSE Jobs (Pakistan)", "LinkedIn Jobs", "Pakistan", OpportunityCategory.TEACHING, "https://www.linkedin.com/jobs/search/?keywords=English%20Teacher%20IGCSE&location=Pakistan", "Open live LinkedIn English teacher roles in Pakistan.", isPriorityCountry = true),
        DirectoryLink("tch_05", "LinkedIn: English / ESOL Jobs (UK)", "LinkedIn Jobs", "UK", OpportunityCategory.TEACHING, "https://www.linkedin.com/jobs/search/?keywords=English%20Teacher%20ESOL&location=United%20Kingdom", "Open live LinkedIn English & ESOL jobs in the UK.", isPriorityCountry = true),
        DirectoryLink("tch_06", "Dave's ESL Cafe — International Jobs", "ESL Cafe", "Global", OpportunityCategory.TEACHING, "https://www.eslcafe.com/jobs/international", "Long-running TEFL/ESL board (China, Korea, Gulf)."),
        DirectoryLink("tch_07", "Dave's ESL Cafe — Korea Job Board", "ESL Cafe", "South Korea", OpportunityCategory.TEACHING, "https://www.eslcafe.com/jobs/korea", "Direct hagwon & university ESL roles in Korea.", isPriorityCountry = true),
        DirectoryLink("tch_08", "Dave's ESL Cafe — China Job Board", "ESL Cafe", "China", OpportunityCategory.TEACHING, "https://www.eslcafe.com/jobs/china", "Direct school & university English jobs in China.", isPriorityCountry = true),
        DirectoryLink("tch_09", "TEFL.com Job Search", "TEFL.com", "Global", OpportunityCategory.TEACHING, "https://www.tefl.com/job-seeker/", "Verified international TEFL/CELTA postings."),
        DirectoryLink("tch_10", "Teach Away Global Jobs", "Teach Away", "UAE / Asia / Global", OpportunityCategory.TEACHING, "https://www.teachaway.com/teach-abroad", "Licensed, ESL & Gulf international school jobs.", isPriorityCountry = true),
        DirectoryLink("tch_11", "SeriousTeachers ESL Board", "SeriousTeachers", "Global", OpportunityCategory.TEACHING, "https://www.seriousteachers.com/", "Direct ESL school listings worldwide."),
        DirectoryLink("tch_12", "ESLbase Job Board", "ESLbase", "Global", OpportunityCategory.TEACHING, "https://www.eslbase.com/jobs/", "Curated TEFL jobs across Asia, Europe & Gulf."),
        DirectoryLink("tch_13", "EPIK (English Program in Korea)", "NIIED Korea", "South Korea", OpportunityCategory.TEACHING, "https://www.epik.go.kr/", "Official South Korea public school English program.", isPriorityCountry = true),
        DirectoryLink("tch_14", "Korvia Consulting (Korea)", "Korvia", "South Korea", OpportunityCategory.TEACHING, "https://www.korvia.com/", "Public & private English teaching placements.", isPriorityCountry = true),
        DirectoryLink("tch_15", "Reach To Teach Recruiting", "Reach To Teach", "China / Asia", OpportunityCategory.TEACHING, "https://www.reachtoteachrecruiting.com/", "ESL placements in China, Korea, Taiwan & more.", isPriorityCountry = true),
        DirectoryLink("tch_16", "eChinaCities Teaching Jobs", "eChinaCities", "China", OpportunityCategory.TEACHING, "https://jobs.echinacities.com/", "English teaching & international school roles in China.", isPriorityCountry = true),
        DirectoryLink("tch_17", "TES International Teaching Jobs", "TES", "UK / UAE / Global", OpportunityCategory.TEACHING, "https://www.tes.com/jobs/", "IGCSE, A-Level & British curriculum school jobs.", isPriorityCountry = true),
        DirectoryLink("tch_18", "Times Higher Education UniJobs", "THE", "UK / Global", OpportunityCategory.TEACHING, "https://www.timeshighereducation.com/unijobs/", "University & Higher Education faculty jobs.", isPriorityCountry = true),
        DirectoryLink("tch_19", "Jobs.ac.uk (UK Higher Ed)", "Jobs.ac.uk", "UK", OpportunityCategory.TEACHING, "https://www.jobs.ac.uk/", "UK university lecturing, EAP & research roles.", isPriorityCountry = true),
        DirectoryLink("tch_20", "HigherEdJobs Global", "HigherEdJobs", "Global", OpportunityCategory.TEACHING, "https://www.higheredjobs.com/", "University faculty, English & student affairs."),
        DirectoryLink("tch_21", "British Council Careers", "British Council", "Global / Pakistan / UK", OpportunityCategory.TEACHING, "https://careers.britishcouncil.org/", "Official British Council teaching & center roles.", isPriorityCountry = true),
        DirectoryLink("tch_22", "GoAbroad Teach English Directory", "GoAbroad", "Global", OpportunityCategory.TEACHING, "https://www.goabroad.com/teach-abroad", "Verified programs & schools hiring abroad."),
        DirectoryLink("tch_23", "GoOverseas Teach Abroad", "GoOverseas", "Global", OpportunityCategory.TEACHING, "https://www.gooverseas.com/teach-abroad", "Reviewed TEFL programs & school employers."),
        DirectoryLink("tch_24", "Teacher Record — TEFL Jobs & Cert", "Teacher Record", "China / Asia / Global", OpportunityCategory.TEACHING, "https://www.teacherrecord.com/", "Free 120h TEFL, verified profile & online/in-person ESL jobs.", isPriorityCountry = true),
        DirectoryLink("tch_25", "Preply Online English Tutoring", "Preply", "Remote", OpportunityCategory.TEACHING, "https://preply.com/en/teach", "Teach English online at your own rate (Google Sign-In supported)."),
        DirectoryLink("tch_26", "Italki Online Teaching", "Italki", "Remote", OpportunityCategory.TEACHING, "https://www.italki.com/en/teach", "Freelance online English marketplace (Google Sign-In supported)."),
        DirectoryLink("tch_27", "Cambly Online Tutoring", "Cambly", "Remote", OpportunityCategory.TEACHING, "https://www.cambly.com/en/tutors", "Flexible conversational English tutoring online."),
        DirectoryLink("tch_28", "NativeCamp Online ESL", "NativeCamp", "Remote", OpportunityCategory.TEACHING, "https://nativecamp.net/", "24/7 flexible online English tutoring platform."),
        DirectoryLink("tch_29", "Engoo Online English Tutors", "Engoo", "Remote", OpportunityCategory.TEACHING, "https://engoo.com/teachers", "25-minute online ESL lessons with provided curriculum."),
        DirectoryLink("tch_30", "Novakid Online English", "Novakid", "Remote", OpportunityCategory.TEACHING, "https://www.novakidschool.com/", "Online English teaching for young learners."),
        DirectoryLink("tch_31", "TEFL.org Jobs Centre", "TEFL.org", "UK / Global / Remote", OpportunityCategory.TEACHING, "https://www.tefl.org/", "Online & in-person TEFL positions from accredited job board.", isPriorityCountry = true)
    )

    private val callCenterBoards: List<DirectoryLink> = listOf(
        DirectoryLink("cc_01", "LinkedIn: Call Center / CSR (Pakistan)", "LinkedIn Jobs", "Pakistan", OpportunityCategory.CALL_CENTER, "https://www.linkedin.com/jobs/search/?keywords=Call%20Center%20Customer%20Support&location=Pakistan", "Live English CSR & BPO jobs in Pakistan.", isPriorityCountry = true),
        DirectoryLink("cc_02", "LinkedIn: Call Center / Support (UAE)", "LinkedIn Jobs", "UAE", OpportunityCategory.CALL_CENTER, "https://www.linkedin.com/jobs/search/?keywords=Call%20Center%20Customer%20Service&location=United%20Arab%20Emirates", "Live call center & client service jobs in Dubai/UAE.", isPriorityCountry = true),
        DirectoryLink("cc_03", "LinkedIn: Customer Support (UK)", "LinkedIn Jobs", "UK", OpportunityCategory.CALL_CENTER, "https://www.linkedin.com/jobs/search/?keywords=Customer%20Support%20Call%20Center&location=United%20Kingdom", "Live customer support jobs across the UK.", isPriorityCountry = true),
        DirectoryLink("cc_04", "LinkedIn: Remote English Support", "LinkedIn Jobs", "Remote", OpportunityCategory.CALL_CENTER, "https://www.linkedin.com/jobs/search/?keywords=English%20Customer%20Support&f_WT=2", "Worldwide remote English support jobs."),
        DirectoryLink("cc_05", "LinkedIn: English Support (China)", "LinkedIn Jobs", "China", OpportunityCategory.CALL_CENTER, "https://www.linkedin.com/jobs/search/?keywords=English%20Customer%20Support&location=China", "Multilingual & English support roles in China.", isPriorityCountry = true),
        DirectoryLink("cc_06", "LinkedIn: English Support (South Korea)", "LinkedIn Jobs", "South Korea", OpportunityCategory.CALL_CENTER, "https://www.linkedin.com/jobs/search/?keywords=English%20Customer%20Support&location=South%20Korea", "English customer service roles in Korea.", isPriorityCountry = true),
        DirectoryLink("cc_07", "Rozee.pk Call Center & BPO Jobs", "Rozee.pk", "Pakistan", OpportunityCategory.CALL_CENTER, "https://www.rozee.pk/job/jsearch/q/call%20center", "Leading Pakistani job portal for BPO & CSR.", isPriorityCountry = true),
        DirectoryLink("cc_08", "Bayt.com Customer Service Jobs (UAE)", "Bayt", "UAE / Gulf", OpportunityCategory.CALL_CENTER, "https://www.bayt.com/en/uae/jobs/customer-service-jobs/", "Call center & support listings in UAE.", isPriorityCountry = true),
        DirectoryLink("cc_09", "GulfTalent Customer Service (UAE)", "GulfTalent", "UAE / Gulf", OpportunityCategory.CALL_CENTER, "https://www.gulftalent.com/uae/jobs/customer-service", "Client service jobs in Dubai & Abu Dhabi.", isPriorityCountry = true),
        DirectoryLink("cc_10", "Naukrigulf Call Center Jobs", "Naukrigulf", "UAE / Gulf", OpportunityCategory.CALL_CENTER, "https://www.naukrigulf.com/call-center-jobs-in-uae", "Dedicated Gulf BPO & call center board.", isPriorityCountry = true),
        DirectoryLink("cc_11", "Reed.co.uk Customer Service Jobs", "Reed", "UK", OpportunityCategory.CALL_CENTER, "https://www.reed.co.uk/jobs/customer-service-jobs", "Verified UK call center & contact center jobs.", isPriorityCountry = true),
        DirectoryLink("cc_12", "Totaljobs Call Center (UK)", "Totaljobs", "UK", OpportunityCategory.CALL_CENTER, "https://www.totaljobs.com/jobs/call-centre", "UK customer care & inbound agent jobs.", isPriorityCountry = true),
        DirectoryLink("cc_13", "Remotive Remote Customer Support", "Remotive", "Remote", OpportunityCategory.CALL_CENTER, "https://remotive.com/remote-jobs/customer-support", "Curated remote English support roles."),
        DirectoryLink("cc_14", "We Work Remotely Support", "We Work Remotely", "Remote", OpportunityCategory.CALL_CENTER, "https://weworkremotely.com/categories/remote-customer-support-jobs", "Top remote customer support job board."),
        DirectoryLink("cc_15", "Indeed Customer Support Search", "Indeed", "Global", OpportunityCategory.CALL_CENTER, "https://www.indeed.com/q-remote-english-customer-support-jobs.html", "Broad remote English support listings.")
    )

    private val hrBoards: List<DirectoryLink> = listOf(
        DirectoryLink("hr_01", "LinkedIn: HR & Recruiter Jobs (Pakistan)", "LinkedIn Jobs", "Pakistan", OpportunityCategory.HR, "https://www.linkedin.com/jobs/search/?keywords=Human%20Resources%20Recruiter&location=Pakistan", "Live HR, recruitment & coordinator roles in Pakistan.", isPriorityCountry = true),
        DirectoryLink("hr_02", "LinkedIn: HR & Talent Jobs (UAE)", "LinkedIn Jobs", "UAE", OpportunityCategory.HR, "https://www.linkedin.com/jobs/search/?keywords=Human%20Resources&location=United%20Arab%20Emirates", "Live HR & people ops jobs in Dubai/Abu Dhabi.", isPriorityCountry = true),
        DirectoryLink("hr_03", "LinkedIn: HR Jobs (UK)", "LinkedIn Jobs", "UK", OpportunityCategory.HR, "https://www.linkedin.com/jobs/search/?keywords=Human%20Resources&location=United%20Kingdom", "Live HR advisor, generalist & L&D jobs in UK.", isPriorityCountry = true),
        DirectoryLink("hr_04", "LinkedIn: HR Jobs (China)", "LinkedIn Jobs", "China", OpportunityCategory.HR, "https://www.linkedin.com/jobs/search/?keywords=Human%20Resources%20English&location=China", "English-speaking HR & talent roles in China.", isPriorityCountry = true),
        DirectoryLink("hr_05", "LinkedIn: HR Jobs (South Korea)", "LinkedIn Jobs", "South Korea", OpportunityCategory.HR, "https://www.linkedin.com/jobs/search/?keywords=Human%20Resources%20English&location=South%20Korea", "English-speaking HR & recruiter roles in Korea.", isPriorityCountry = true),
        DirectoryLink("hr_06", "LinkedIn: Remote HR & People Ops", "LinkedIn Jobs", "Remote", OpportunityCategory.HR, "https://www.linkedin.com/jobs/search/?keywords=Human%20Resources%20Recruiter&f_WT=2", "Worldwide remote HR & recruitment jobs."),
        DirectoryLink("hr_07", "Rozee.pk HR & Admin Jobs", "Rozee.pk", "Pakistan", OpportunityCategory.HR, "https://www.rozee.pk/job/jsearch/q/human%20resources", "Leading Pakistan HR & recruitment portal.", isPriorityCountry = true),
        DirectoryLink("hr_08", "Bayt.com HR Jobs (UAE)", "Bayt", "UAE / Gulf", OpportunityCategory.HR, "https://www.bayt.com/en/uae/jobs/human-resources-jobs/", "Human resources & admin jobs across UAE.", isPriorityCountry = true),
        DirectoryLink("hr_09", "GulfTalent HR & Recruitment (UAE)", "GulfTalent", "UAE / Gulf", OpportunityCategory.HR, "https://www.gulftalent.com/uae/jobs/human-resources", "HR roles at Gulf employers.", isPriorityCountry = true),
        DirectoryLink("hr_10", "PeopleManagement Jobs (CIPD UK)", "CIPD", "UK", OpportunityCategory.HR, "https://jobs.peoplemanagement.co.uk/", "Official UK HR & L&D job board.", isPriorityCountry = true),
        DirectoryLink("hr_11", "Reed.co.uk HR & Recruitment Jobs", "Reed", "UK", OpportunityCategory.HR, "https://www.reed.co.uk/jobs/human-resources-jobs", "Verified UK HR generalist & assistant jobs.", isPriorityCountry = true),
        DirectoryLink("hr_12", "SHRM HR Jobs Board", "SHRM", "Global", OpportunityCategory.HR, "https://jobs.shrm.org/", "Global Human Resources career network."),
        DirectoryLink("hr_13", "Remotive Remote HR Jobs", "Remotive", "Remote", OpportunityCategory.HR, "https://remotive.com/remote-jobs/hr", "Curated remote HR & people operations."),
        DirectoryLink("hr_14", "Jobicy Remote HR Listings", "Jobicy", "Remote", OpportunityCategory.HR, "https://jobicy.com/jobs-hr", "Remote recruiting, onboarding & HR roles."),
        DirectoryLink("hr_15", "Indeed HR & Talent Search", "Indeed", "Global", OpportunityCategory.HR, "https://www.indeed.com/q-remote-human-resources-jobs.html", "Global remote HR & recruiter listings.")
    )
}
