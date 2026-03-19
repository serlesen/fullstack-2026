import { UserList } from './components/UserList';
import { ItemList } from './components/ItemList';
import './App.css';

function App() {
  return (
    <main style={{ maxWidth: '800px', margin: '0 auto', padding: '2rem' }}>
      <h1>Fullstack 2026</h1>
      <p>Spring Boot 3.4 + React 19 + Vite</p>
      <hr />
      <UserList />
      <hr />
      <ItemList />
    </main>
  );
}

export default App;
