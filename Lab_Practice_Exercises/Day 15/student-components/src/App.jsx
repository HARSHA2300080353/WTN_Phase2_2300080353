import Header from "./components/Header.jsx";
import Footer from "./components/Footer.jsx";
import StudentList from "./components/StudentList.jsx";
import StudentDetails from "./components/StudentDetails.jsx";
import "./App.css";

function App() {
  return (
      <div className="app">
        <Header />

        <main className="content">
          <StudentList />
          <StudentDetails />
        </main>

        <Footer />
      </div>
  );
}

export default App;