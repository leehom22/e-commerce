export type MockProduct = { id: number; name: string; category: string; price: number; originalPrice: number; rating: number; sold: string; image: string; badge?: string };
export const categories = [{ name: 'Beauty', icon: '✦' }, { name: 'Home living', icon: '⌂' }, { name: 'Electronics', icon: '◈' }, { name: 'Fashion', icon: '◌' }, { name: 'Groceries', icon: '◒' }, { name: 'Sports', icon: '◉' }, { name: 'Books', icon: '▤' }, { name: 'Pet care', icon: '♧' }];
export const products: MockProduct[] = [
  { id: 1, name: 'Cloud-soft everyday sneakers', category: 'Fashion', price: 79.9, originalPrice: 119, rating: 4.9, sold: '3.2k sold', image: 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=700&q=80', badge: '28% off' },
  { id: 2, name: 'Ceramic pour-over set', category: 'Home living', price: 54, originalPrice: 75, rating: 4.8, sold: '890 sold', image: 'https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?auto=format&fit=crop&w=700&q=80', badge: 'Limited' },
  { id: 3, name: 'Noise-free wireless headphones', category: 'Electronics', price: 129, originalPrice: 169, rating: 4.7, sold: '1.1k sold', image: 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=700&q=80', badge: '24% off' },
  { id: 4, name: 'Daily glow vitamin serum', category: 'Beauty', price: 32.5, originalPrice: 45, rating: 4.9, sold: '5.7k sold', image: 'https://images.unsplash.com/photo-1620916566398-39f1143ab7be?auto=format&fit=crop&w=700&q=80' },
  { id: 5, name: 'Compact travel backpack', category: 'Fashion', price: 68, originalPrice: 89, rating: 4.8, sold: '2.1k sold', image: 'https://images.unsplash.com/photo-1553062407-98eeb64c6a62?auto=format&fit=crop&w=700&q=80' },
  { id: 6, name: 'Handcrafted amber tumbler', category: 'Home living', price: 25, originalPrice: 31, rating: 4.6, sold: '690 sold', image: 'https://images.unsplash.com/photo-1514228742587-6b1558fcca3d?auto=format&fit=crop&w=700&q=80' },
];
export const cartItems = products.slice(0, 2).map((product, index) => ({ ...product, quantity: index + 1 }));
