-- ============================================================================
-- 1. SEED PETS (22 rows: pet_id 1..22)
-- Preserves P001 Bruno, P002 Luna, P003 Max from SampleDataLoader.java
-- ============================================================================
INSERT INTO pet (pet_code, pet_name, species, breed, age_years, gender, adoption_fee, adoption_status, intake_date) VALUES
('P001', 'Bruno',   'Dog',    'Labrador',           3, 'MALE',   2500.00, 'AVAILABLE', '2026-09-01'),
('P002', 'Luna',    'Cat',    'Persian',            2, 'FEMALE', 1800.00, 'AVAILABLE', '2026-09-03'),
('P003', 'Max',     'Dog',    'Beagle',             4, 'MALE',   2200.00, 'AVAILABLE', '2026-09-05'),
('P004', 'Bella',   'Dog',    'Golden Retriever',   2, 'FEMALE', 3000.00, 'ADOPTED',   '2026-09-07'),
('P005', 'Charlie', 'Dog',    'Indie Pariah',       3, 'MALE',   1000.00, 'ADOPTED',   '2026-09-09'),
('P006', 'Milo',    'Cat',    'Siamese',            1, 'MALE',   1500.00, 'ADOPTED',   '2026-09-11'),
('P007', 'Daisy',   'Dog',    'Pomeranian',         5, 'FEMALE', 1700.00, 'AVAILABLE', '2026-09-14'),
('P008', 'Oliver',  'Cat',    'Maine Coon',         3, 'MALE',   2400.00, 'ADOPTED',   '2026-09-16'),
('P009', 'Rocky',   'Dog',    'German Shepherd',    4, 'MALE',   2800.00, 'AVAILABLE', '2026-09-18'),
('P010', 'Coco',    'Rabbit', 'Holland Lop',        1, 'FEMALE',  900.00, 'ADOPTED',   '2026-09-20'),
('P011', 'Simba',   'Cat',    'Bengal',             2, 'MALE',   2100.00, 'AVAILABLE', '2026-09-23'),
('P012', 'Ruby',    'Dog',    'Cocker Spaniel',     3, 'FEMALE', 2000.00, 'ADOPTED',   '2026-09-25'),
('P013', 'Leo',     'Dog',    'Shih Tzu',           6, 'MALE',   1600.00, 'AVAILABLE', '2026-09-28'),
('P014', 'Chloe',   'Cat',    'British Shorthair',  2, 'FEMALE', 2300.00, 'AVAILABLE', '2026-10-01'),
('P015', 'Buddy',   'Dog',    'Pug',                4, 'MALE',   1900.00, 'AVAILABLE', '2026-10-04'),
('P016', 'Nala',    'Cat',    'Ragdoll',            1, 'FEMALE', 2200.00, 'AVAILABLE', '2026-10-07'),
('P017', 'Zeus',    'Dog',    'Rottweiler',         3, 'MALE',   3200.00, 'AVAILABLE', '2026-10-10'),
('P018', 'Kiwi',    'Bird',   'Cockatiel',          2, 'FEMALE',  750.00, 'AVAILABLE', '2026-10-13'),
('P019', 'Oscar',   'Dog',    'Dachshund',          5, 'MALE',   1750.00, 'AVAILABLE', '2026-10-16'),
('P020', 'Misty',   'Cat',    'Indian Billi',       3, 'FEMALE',  800.00, 'AVAILABLE', '2026-10-19'),
('P021', 'Cooper',  'Dog',    'Boxer',              2, 'MALE',   2600.00, 'AVAILABLE', '2026-10-22'),
('P022', 'Snowy',   'Rabbit', 'Angora',             1, 'FEMALE',  950.00, 'AVAILABLE', '2026-10-25');

-- ============================================================================
-- 2. SEED PET_TRAITS (48 rows across all 22 pets)
-- ============================================================================
INSERT INTO pet_trait (pet_id, trait_name) VALUES
(1,  'Friendly'),      (1,  'Trained'),            (1,  'Active'),
(2,  'Gentle'),        (2,  'Indoor'),             (2,  'Calm'),
(3,  'Loyal'),         (3,  'Playful'),            (3,  'Energetic'),
(4,  'Affectionate'),  (4,  'Kid-Friendly'),
(5,  'Alert'),         (5,  'Obedient'),
(6,  'Curious'),       (6,  'Vocal'),
(7,  'Cheerful'),      (7,  'Apartment-Friendly'),
(8,  'Calm'),          (8,  'Fluffy'),
(9,  'Protective'),    (9,  'Intelligent'),        (9,  'Trained'),
(10, 'Quiet'),         (10, 'Gentle'),
(11, 'Agile'),         (11, 'Playful'),
(12, 'Sweet'),         (12, 'Social'),
(13, 'Calm'),          (13, 'Lap-Dog'),
(14, 'Independent'),   (14, 'Clean'),
(15, 'Funny'),         (15, 'Low-Exercise'),
(16, 'Docile'),        (16, 'Indoor'),
(17, 'Confident'),     (17, 'Loyal'),
(18, 'Musical'),       (18, 'Hand-Tamed'),
(19, 'Brave'),         (19, 'Curious'),
(20, 'Adaptable'),     (20, 'Affectionate'),
(21, 'Athletic'),      (21, 'Playful'),
(22, 'Shy'),           (22, 'Gentle');

-- ============================================================================
-- 3. SEED ADOPTERS (22 rows: adopter_id 1..22)
-- Note: Adopters 21 (Manish Tiwari) and 22 (Keerthi Suresh) intentionally have
--       zero adoption applications to demonstrate LEFT JOIN behavior.
-- ============================================================================
INSERT INTO adopter (adopter_code, full_name, email, phone, city, registered_at) VALUES
('A001', 'John',              'john@example.com',           '555-0101', 'Chennai',    '2026-08-15 09:30:00'),
('A002', 'Priya Nair',        'priya.nair@example.com',     '555-0102', 'Bengaluru',  '2026-08-16 10:15:00'),
('A003', 'Arjun Mehta',       'arjun.mehta@example.com',    '555-0103', 'Hyderabad',  '2026-08-18 11:00:00'),
('A004', 'Sneha Iyer',        'sneha.iyer@example.com',     '555-0104', 'Chennai',    '2026-08-20 14:20:00'),
('A005', 'Rohan Verma',       'rohan.verma@example.com',    '555-0105', 'Pune',       '2026-08-22 16:05:00'),
('A006', 'Ananya Rao',        'ananya.rao@example.com',     '555-0106', 'Bengaluru',  '2026-08-24 12:10:00'),
('A007', 'Vikram Patel',      'vikram.patel@example.com',   '555-0107', 'Mumbai',     '2026-08-26 15:40:00'),
('A008', 'Meera Krishnan',    'meera.k@example.com',        '555-0108', 'Chennai',    '2026-08-28 10:50:00'),
('A009', 'Karthik Subramani', 'karthik.s@example.com',      '555-0109', 'Coimbatore', '2026-09-01 17:15:00'),
('A010', 'Divya Menon',       'divya.menon@example.com',    '555-0110', 'Kochi',      '2026-09-03 11:00:00'),
('A011', 'Siddharth Joshi',   'sid.joshi@example.com',      '555-0111', 'Pune',       '2026-09-05 09:30:00'),
('A012', 'Neha Kapoor',       'neha.kapoor@example.com',    '555-0112', 'Delhi',      '2026-09-07 13:25:00'),
('A013', 'Aditya Sharma',     'aditya.sharma@example.com',  '555-0113', 'Hyderabad',  '2026-09-09 16:45:00'),
('A014', 'Kavya Reddy',       'kavya.reddy@example.com',    '555-0114', 'Bengaluru',  '2026-09-12 10:20:00'),
('A015', 'Nikhil Gupta',      'nikhil.gupta@example.com',   '555-0115', 'Mumbai',     '2026-09-15 14:55:00'),
('A016', 'Pooja Bhat',        'pooja.bhat@example.com',     '555-0116', 'Mysuru',     '2026-09-18 11:40:00'),
('A017', 'Rahul Deshmukh',    'rahul.d@example.com',        '555-0117', 'Pune',       '2026-09-21 15:10:00'),
('A018', 'Ishita Banerjee',   'ishita.b@example.com',       '555-0118', 'Kolkata',    '2026-09-24 12:35:00'),
('A019', 'Varun Malhotra',    'varun.m@example.com',        '555-0119', 'Delhi',      '2026-09-27 09:50:00'),
('A020', 'Lakshmi Narayanan', 'lakshmi.n@example.com',      '555-0120', 'Chennai',    '2026-10-01 17:00:00'),
('A021', 'Manish Tiwari',     'manish.t@example.com',       '555-0121', 'Jaipur',     '2026-10-05 11:20:00'),
('A022', 'Keerthi Suresh',    'keerthi.s@example.com',      '555-0122', 'Madurai',    '2026-10-08 14:10:00');

-- ============================================================================
-- 4. SEED ADOPTION_APPLICATIONS (24 rows: application_id 1..24)
-- Statuses:
--   - 6 APPROVED     (pets 4, 5, 6, 8, 10, 12 -> strictly 1 approved per pet)
--   - 6 SUBMITTED
--   - 5 UNDER_REVIEW
--   - 4 REJECTED
--   - 3 CANCELLED
-- Multiple applications exist for pets 1 (3), 2 (2), 4 (2), 9 (2), 11 (2), 14 (2).
-- ============================================================================
INSERT INTO adoption_application (application_code, pet_id, adopter_id, application_date, reason, status, review_notes) VALUES
('APP001', 4,  1,  '2026-09-10', 'Looking for an affectionate family dog',             'APPROVED',     'Home visit passed; approved by Sarah'),
('APP002', 5,  2,  '2026-09-12', 'Experienced dog owner with spacious garden',         'APPROVED',     'Verified references and yard space'),
('APP003', 6,  3,  '2026-09-14', 'Want an indoor Siamese cat for apartment living',    'APPROVED',     'Approved after shelter meetup'),
('APP004', 8,  4,  '2026-09-18', 'Love calm long-haired Maine Coon cats',              'APPROVED',     'Home check passed'),
('APP005', 10, 5,  '2026-09-22', 'Have dedicated indoor rabbit playpen and hutch',     'APPROVED',     'Approved; home visit scheduled next'),
('APP006', 12, 6,  '2026-09-27', 'Seeking gentle companion for morning walks',         'APPROVED',     'Approved; awaiting rescheduled home visit'),
('APP007', 4,  7,  '2026-09-11', 'Interested in adopting Bella for family',            'REJECTED',     'Competing application APP001 approved'),
('APP008', 1,  8,  '2026-10-02', 'Active runner seeking friendly Labrador',            'SUBMITTED',    NULL),
('APP009', 1,  9,  '2026-10-04', 'Family with kids looking for trained dog',           'UNDER_REVIEW', 'Reference verification in progress'),
('APP010', 1,  10, '2026-10-05', 'Have fenced backyard and prior Labrador experience', 'REJECTED',     'Adopter relocated out of service area'),
('APP011', 2,  11, '2026-10-07', 'Quiet apartment ideal for Persian cat Luna',         'UNDER_REVIEW', 'Reviewing pet-friendly lease agreement'),
('APP012', 2,  12, '2026-10-08', 'Work from home and want a calm indoor cat',          'CANCELLED',    'Applicant withdrew due to travel'),
('APP013', 3,  13, '2026-10-10', 'Looking for playful Beagle for weekend hikes',       'SUBMITTED',    NULL),
('APP014', 7,  14, '2026-10-12', 'Apartment-friendly dog suited for elderly parents',  'UNDER_REVIEW', 'Awaiting home inspection report'),
('APP015', 9,  15, '2026-10-14', 'Experienced handler for German Shepherd',            'UNDER_REVIEW', 'Checking prior large-breed vet history'),
('APP016', 9,  16, '2026-10-15', 'Need guard dog for rural farmhouse',                 'REJECTED',     'Shelter policy requires indoor companionship'),
('APP017', 11, 17, '2026-10-17', 'Want an active Bengal cat as companion',             'SUBMITTED',    NULL),
('APP018', 11, 18, '2026-10-18', 'Love energetic cats and have cat-proof balcony',     'CANCELLED',    'Applicant adopted another rescue locally'),
('APP019', 14, 19, '2026-10-20', 'Quiet home suitable for British Shorthair',          'UNDER_REVIEW', 'Scheduled pre-adoption screening'),
('APP020', 14, 20, '2026-10-21', 'Seeking clean indoor cat for family',                'SUBMITTED',    NULL),
('APP021', 15, 7,  '2026-10-23', 'Want a low-exercise Pug for compact apartment',      'SUBMITTED',    NULL),
('APP022', 17, 1,  '2026-10-25', 'Second pet adoption for Bella companion',            'SUBMITTED',    NULL),
('APP023', 19, 2,  '2026-10-27', 'Interested in Dachshund Oscar',                      'CANCELLED',    'Applicant requested pause on second pet'),
('APP024', 21, 16, '2026-10-29', 'Need athletic Boxer for outdoor running',            'REJECTED',     'Insufficient enclosed yard height');

-- ============================================================================
-- 5. SEED HOME_VISITS (20 rows: visit_id 1..20)
-- Note:
--   - Applications 1, 2, 3, 4 (APPROVED) have COMPLETED home visits.
--   - Application 5 (APPROVED, Rohan Verma) has only a SCHEDULED visit.
--   - Application 6 (APPROVED, Ananya Rao) has only a CANCELLED visit.
-- ============================================================================
INSERT INTO home_visit (application_id, inspector_name, scheduled_at, visit_status, visit_notes) VALUES
(1,  'Sarah',            '2026-09-12 10:00:00', 'COMPLETED', 'Clean home, safe fenced garden verified'),
(2,  'Deepak Raj',       '2026-09-14 14:30:00', 'COMPLETED', 'Spacious yard and shaded kennel area'),
(3,  'Nandini Kulkarni', '2026-09-16 11:00:00', 'COMPLETED', 'Balcony mesh installed for indoor cat safety'),
(4,  'Sarah',            '2026-09-20 16:00:00', 'COMPLETED', 'Calm household, all requirements met'),
(5,  'Manoj Pillai',     '2026-10-30 10:30:00', 'SCHEDULED', 'Upcoming rabbit enclosure verification'),
(6,  'Sarah',            '2026-10-02 15:00:00', 'CANCELLED', 'Reschedule requested by adopter due to illness'),
(9,  'Deepak Raj',       '2026-10-10 11:30:00', 'COMPLETED', 'Family met; yard fencing satisfactory'),
(11, 'Nandini Kulkarni', '2026-10-12 13:00:00', 'SCHEDULED', 'Apartment lease inspection booked'),
(12, 'Sarah',            '2026-10-13 10:00:00', 'CANCELLED', 'Application withdrawn before visit'),
(14, 'Manoj Pillai',     '2026-10-16 16:30:00', 'COMPLETED', 'Ground-floor flat suitable for senior pet'),
(15, 'Deepak Raj',       '2026-10-18 09:30:00', 'SCHEDULED', 'Inspecting 6-foot boundary wall'),
(16, 'Ritu Chatterjee',  '2026-10-17 12:00:00', 'COMPLETED', 'Unsuitable outdoor-only housing noted'),
(18, 'Nandini Kulkarni', '2026-10-20 14:00:00', 'CANCELLED', 'Cancelled after applicant withdrew'),
(19, 'Sarah',            '2026-10-24 11:00:00', 'SCHEDULED', 'Initial apartment check scheduled'),
(8,  'Ritu Chatterjee',  '2026-10-26 15:30:00', 'SCHEDULED', 'First-stage screening visit'),
(13, 'Manoj Pillai',     '2026-10-28 10:00:00', 'SCHEDULED', 'Weekend hiking gear & home check'),
(17, 'Nandini Kulkarni', '2026-10-29 17:00:00', 'SCHEDULED', 'Cat-proofing verification booked'),
(20, 'Sarah',            '2026-10-31 11:30:00', 'SCHEDULED', 'Family readiness check'),
(21, 'Deepak Raj',       '2026-11-02 14:00:00', 'SCHEDULED', 'Elevator & indoor space review'),
(23, 'Ritu Chatterjee',  '2026-10-29 16:00:00', 'CANCELLED', 'Cancelled per applicant request');
