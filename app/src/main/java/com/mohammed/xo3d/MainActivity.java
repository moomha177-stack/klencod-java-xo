
<!DOCTYPE html>
<html lang="ar" dir="rtl">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>XO 3D</title>

<style>
* {
  box-sizing: border-box;
}

body {
  margin: 0;
  min-height: 100vh;
  background: radial-gradient(circle, #243b65, #080d1b);
  color: white;
  font-family: Arial, sans-serif;
  display: flex;
  align-items: center;
  justify-content: center;
}

.container {
  width: 92%;
  max-width: 420px;
  text-align: center;
}

h1 {
  font-size: 42px;
  color: #58d8ff;
  text-shadow: 0 0 20px #168fff;
}

.subtitle {
  color: #bdcce9;
}

.scores {
  display: flex;
  justify-content: space-around;
  margin: 20px 0;
  background: #ffffff12;
  padding: 15px;
  border-radius: 15px;
}

.score {
  font-size: 25px;
  font-weight: bold;
}

.board {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  perspective: 700px;
}

.cell {
  aspect-ratio: 1;
  background: linear-gradient(145deg,#334d79,#111d36);
  border: 2px solid #527bb5;
  border-radius: 17px;
  box-shadow: 0 7px 0 #071326,
              0 12px 20px #0008;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 65px;
  font-weight: bold;
  cursor: pointer;
  transform: rotateX(5deg);
  transition: .2s;
}

.cell:active {
  transform: translateY(5px);
  box-shadow: 0 2px 0 #071326;
}

.x {
  color: #42d7ff;
  text-shadow: 0 0 18px #00aaff;
}

.o {
  color: #ff587c;
  text-shadow: 0 0 18px #ff245a;
}

.status {
  margin: 22px 0;
  font-size: 22px;
  color: #fff;
  min-height: 30px;
}

button {
  background: linear-gradient(135deg,#168dff,#754aff);
  color: white;
  border: none;
  padding: 14px 25px;
  border-radius: 12px;
  font-size: 17px;
  margin: 6px;
  font-weight: bold;
}

select {
  padding: 12px;
  border-radius: 10px;
  background: #182b4a;
  color: white;
  border: 1px solid #5478ae;
  font-size: 16px;
}
</style>
</head>

<body>
<div class="container">

<h1>XO 3D</h1>
<p class="subtitle">لعبة التحدي والذكاء</p>

<div class="scores">
  <div>اللاعب X<div class="score" id="sx">0</div></div>
  <div>التعادل<div class="score" id="sd">0</div></div>
  <div>اللاعب O<div class="score" id="so">0</div></div>
</div>

<select id="mode">
  <option value="two">لاعب ضد لاعب</option>
  <option value="computer">لاعب ضد الكمبيوتر</option>
</select>

<div class="board" id="board">
  <div class="cell" data-i="0"></div>
  <div class="cell" data-i="1"></div>
  <div class="cell" data-i="2"></div>
  <div class="cell" data-i="3"></div>
  <div class="cell" data-i="4"></div>
  <div class="cell" data-i="5"></div>
  <div class="cell" data-i="6"></div>
  <div class="cell" data-i="7"></div>
  <div class="cell" data-i="8"></div>
</div>

<div class="status" id="status">دور اللاعب X</div>

<button onclick="resetGame()">لعبة جديدة</button>
<button onclick="resetScores()">تصفير النتائج</button>

</div>

<script>
let cells = Array(9).fill("");
let player = "X";
let finished = false;
let scores = {X:0,O:0,D:0};

const winning = [
 [0,1,2],[3,4,5],[6,7,8],
 [0,3,6],[1,4,7],[2,5,8],
 [0,4,8],[2,4,6]
];

const board = document.getElementById("board");
const statusText = document.getElementById("status");

function checkWinner() {
 for (let line of winning) {
  const [a,b,c] = line;
  if (cells[a] && cells[a]===cells[b] &&
      cells[b]===cells[c]) return cells[a];
 }
 if (cells.every(c=>c!=="")) return "D";
 return null;
}

function updateScreen() {
 document.querySelectorAll(".cell").forEach((cell,i)=>{
  cell.textContent = cells[i];
  cell.className = "cell " + (cells[i]==="X"?"x":cells[i]==="O"?"o":"");
 });
 document.getElementById("sx").textContent=scores.X;
 document.getElementById("so").textContent=scores.O;
 document.getElementById("sd").textContent=scores.D;
}

function finish() {
 let result=checkWinner();
 if (!result) return false;
 finished=true;
 if(result==="D") {
  scores.D++;
  statusText.textContent="تعادل!";
 } else {
  scores[result]++;
  statusText.textContent="الفائز هو "+result+" 🏆";
 }
 updateScreen();
 return true;
}

function move(i) {
 if(finished || cells[i]) return;
 cells[i]=player;
 if(finish()) return;
 player=player==="X"?"O":"X";
 statusText.textContent="دور اللاعب "+player;
 updateScreen();

 if(document.getElementById("mode").value==="computer"
    && player==="O") {
  setTimeout(computerMove,350);
 }
}

function computerMove() {
 if(finished) return;
 let empty=cells.map((v,i)=>v===""?i:-1).filter(i=>i>=0);
 if(!empty.length) return;

 // الفوز إن أمكن، وإلا منع فوز اللاعب
 let choice=-1;

 for(let p of ["O","X"]) {
  for(let i of empty) {
   cells[i]=p;
   let win=checkWinner()===p;
   cells[i]="";
   if(win){choice=i;break;}
  }
  if(choice!==-1) break;
 }

 if(choice===-1) {
  choice=empty[Math.floor(Math.random()*empty.length)];
 }

 cells[choice]="O";
 if(!finish()) {
  player="X";
  statusText.textContent="دور اللاعب X";
 }
 updateScreen();
}

function resetGame() {
 cells=Array(9).fill("");
 player="X";
 finished=false;
 statusText.textContent="دور اللاعب X";
 updateScreen();
}

function resetScores() {
 scores={X:0,O:0,D:0};
 resetGame();
}

document.querySelectorAll(".cell").forEach(cell=>{
 cell.addEventListener("click",()=>{
  if(document.getElementById("mode").value==="computer"
     && player==="O") return;
  move(Number(cell.dataset.i));
 });
});

document.getElementById("mode").addEventListener("change",resetGame);

updateScreen();
</script>
</body>
</html>
