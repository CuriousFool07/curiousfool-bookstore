-- =============================================================
-- CuriousFool BookStore – Database Setup Script
-- Run this AFTER the Spring Boot app has created the tables
-- (spring.jpa.hibernate.ddl-auto=update will auto-create tables)
-- Or use this script to set up manually.
-- =============================================================

CREATE DATABASE IF NOT EXISTS curiousfool_bookstore;
USE curiousfool_bookstore;

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

-- Books table
CREATE TABLE IF NOT EXISTS books (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(255) NOT NULL,
    price DOUBLE NOT NULL,
    category VARCHAR(100) NOT NULL,
    description TEXT,
    image_url VARCHAR(500)
);

-- Cart items table
CREATE TABLE IF NOT EXISTS cart_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    book_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (book_id) REFERENCES books(id)
);

-- Orders table
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    total_amount DOUBLE NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    created_at DATETIME,
    razorpay_order_id VARCHAR(255),
    razorpay_payment_id VARCHAR(255),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Order items table
CREATE TABLE IF NOT EXISTS order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    book_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    price DOUBLE NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (book_id) REFERENCES books(id)
);

-- =============================================================
-- Sample Book Data (20 books across 5 categories)
-- Image URLs use Open Library covers
-- =============================================================

INSERT INTO books (title, author, price, category, description, image_url) VALUES

-- Fiction
('The Alchemist', 'Paulo Coelho', 299.00, 'Fiction',
 'A magical story about Santiago, an Andalusian shepherd boy who journeys from his homeland to the Egyptian desert in search of a treasure buried near the Pyramids.',
 'https://covers.openlibrary.org/b/id/8739161-L.jpg'),

('To Kill a Mockingbird', 'Harper Lee', 349.00, 'Fiction',
 'The unforgettable novel of a childhood in a sleepy Southern town and the crisis of conscience that rocked it. Winner of the Pulitzer Prize.',
 'https://covers.openlibrary.org/b/id/8228691-L.jpg'),

('1984', 'George Orwell', 279.00, 'Fiction',
 'Among the seminal texts of the 20th century, Nineteen Eighty-Four is a rare work that grows more haunting as its futuristic vision of totalitarianism comes closer.',
 'https://covers.openlibrary.org/b/id/8575708-L.jpg'),

('The Great Gatsby', 'F. Scott Fitzgerald', 249.00, 'Fiction',
 'A portrait of the Jazz Age in all of its decadence and excess, Gatsby captured the spirit of the author\'s generation.',
 'https://covers.openlibrary.org/b/id/8432209-L.jpg'),

-- Science & Technology
('Sapiens: A Brief History of Humankind', 'Yuval Noah Harari', 499.00, 'Science',
 'From a renowned historian comes a groundbreaking narrative of humanity\'s creation and evolution that explores the ways in which biology and history have defined us.',
 'https://covers.openlibrary.org/b/id/8396539-L.jpg'),

('A Brief History of Time', 'Stephen Hawking', 399.00, 'Science',
 'Was there a beginning of time? Could time run backwards? Is the universe infinite or does it have boundaries? Stephen Hawking explores these profound questions.',
 'https://covers.openlibrary.org/b/id/8091016-L.jpg'),

('The Code Book', 'Simon Singh', 449.00, 'Science',
 'The science of secrecy from ancient Egypt to quantum cryptography. A thrilling history of how we protect our secrets.',
 'https://covers.openlibrary.org/b/id/3016522-L.jpg'),

-- Self-Help
('Atomic Habits', 'James Clear', 599.00, 'Self-Help',
 'No matter your goals, Atomic Habits offers a proven framework for improving every day. James Clear reveals practical strategies for how to form good habits.',
 'https://covers.openlibrary.org/b/id/10286496-L.jpg'),

('The Power of Now', 'Eckhart Tolle', 449.00, 'Self-Help',
 'A guide to spiritual enlightenment. Tolle makes the relationship between thought, consciousness, and happiness clear and takes readers on an inspiring journey.',
 'https://covers.openlibrary.org/b/id/8091302-L.jpg'),

('Think and Grow Rich', 'Napoleon Hill', 299.00, 'Self-Help',
 'After studying the most successful people of his time, Hill wrote the ultimate guide to achievement. This book teaches you to use the power of the mind to achieve goals.',
 'https://covers.openlibrary.org/b/id/8351960-L.jpg'),

('Deep Work', 'Cal Newport', 499.00, 'Self-Help',
 'Rules for focused success in a distracted world. Cal Newport argues that the ability to perform deep work is becoming increasingly rare at exactly the same time it is becoming valuable.',
 'https://covers.openlibrary.org/b/id/12584226-L.jpg'),

-- Philosophy
('Meditations', 'Marcus Aurelius', 249.00, 'Philosophy',
 'Written as a source for his own guidance and self-improvement, Meditations is a collection of personal writings by Marcus Aurelius, the Roman Emperor from 161 to 180 AD.',
 'https://covers.openlibrary.org/b/id/8091108-L.jpg'),

('The Republic', 'Plato', 299.00, 'Philosophy',
 'Plato\'s seminal work presents one of the most influential philosophical discussions on justice, the ideal state, and the philosopher-king.',
 'https://covers.openlibrary.org/b/id/8223453-L.jpg'),

('Man\'s Search for Meaning', 'Viktor E. Frankl', 349.00, 'Philosophy',
 'A Holocaust survivor and psychiatrist describes his psychotherapeutic method of finding a reason to live. One of the most influential books ever written.',
 'https://covers.openlibrary.org/b/id/8234792-L.jpg'),

-- Biography
('Steve Jobs', 'Walter Isaacson', 599.00, 'Biography',
 'Based on over forty interviews with Steve Jobs conducted over two years, as well as interviews with more than a hundred family members, friends, adversaries, competitors, and colleagues.',
 'https://covers.openlibrary.org/b/id/7984916-L.jpg'),

('Elon Musk', 'Walter Isaacson', 699.00, 'Biography',
 'The inside story of the man who controls X/Twitter, Tesla, SpaceX, and more. A riveting account of one of the most compelling and controversial figures of our time.',
 'https://covers.openlibrary.org/b/id/13300338-L.jpg'),

('The Diary of a Young Girl', 'Anne Frank', 279.00, 'Biography',
 'Anne Frank\'s diary, written while in hiding during the German occupation of the Netherlands, has become one of the most widely read accounts of the Holocaust.',
 'https://covers.openlibrary.org/b/id/8232023-L.jpg'),

('Long Walk to Freedom', 'Nelson Mandela', 499.00, 'Biography',
 'The autobiography of Nelson Mandela, his childhood in a rural village, his education, his 27 years in prison, and his ascent to the presidency of South Africa.',
 'https://covers.openlibrary.org/b/id/8226991-L.jpg'),

('Leonardo da Vinci', 'Walter Isaacson', 649.00, 'Biography',
 'Based on thousands of pages from Leonardo\'s notebooks and new discoveries about his life and work, this biography offers a penetrating look at his beautiful mind.',
 'https://covers.openlibrary.org/b/id/8739095-L.jpg'),

('Wings of Fire', 'A.P.J. Abdul Kalam', 399.00, 'Biography',
 'The autobiography of A.P.J. Abdul Kalam, one of India\'s most distinguished scientists who later became the President of India. An inspiring story of perseverance.',
 'https://covers.openlibrary.org/b/id/8091561-L.jpg');
