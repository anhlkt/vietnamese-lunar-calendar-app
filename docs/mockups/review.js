const get = id => document.getElementById(id);
const days = Array.from({length:31}, (_, i) => i + 1);
const solar = d => String(d).padStart(2,'0') + '/12/2026';
const lunar = d => d < 9 ? (d + 22) + '/10' : (d - 8) + '/11';
const weekday = d => ['Thứ Hai','Thứ Ba','Thứ Tư','Thứ Năm','Thứ Sáu','Thứ Bảy','Chủ Nhật'][d % 7];
const lunarTitle = d => {
  const [day, month] = lunar(d).split('/');
  return (day <= 10 ? 'Mùng ' : '') + day + ' tháng ' + month;
};
let selected = 15, filtered = false, reversed = false, current = null;
const records = [
  {day:15,title:'Sinh nhật mẹ',kind:'Sinh nhật',note:'Ăn tối cùng gia đình',lunar:false},
  {day:18,title:'Ngày giỗ ông',kind:'Ngày giỗ',note:'',lunar:true},
  {day:24,title:'Họp mặt cuối năm',kind:'Khác',note:'',lunar:false}
];
function choose(day) {
  selected = day;
  render();
  direction(reversed);
  get('calculation').replaceChildren();
}
function button(text, action) {
  const element = document.createElement('button');
  element.textContent = text;
  element.onclick = action;
  return element;
}
function render() {
  get('banner').innerHTML = '<strong>'+selected+'</strong><div><b>'+weekday(selected)+'</b><br>'+lunarTitle(selected)+'<br>Năm Bính Ngọ</div>';
  get('grid').innerHTML = ['T2','T3','T4','T5','T6','T7','CN'].map(label=>'<span>'+label+'</span>').join('')+'<i></i>';
  for (const d of days) {
    const cell = button(d,()=>choose(d));
    cell.innerHTML += '<small>'+lunar(d)+'</small>';
    cell.classList.toggle('active',selected===d);
    cell.classList.toggle('now',d===15);
    cell.classList.toggle('marked',records.some(e=>e.day===d));
    get('grid').append(cell);
  }
  const inDay = records.filter(e=>e.day===selected);
  const future = records.filter(e=>e.day>15 && e.day!==selected).sort((a,b)=>a.day-b.day).slice(0,5);
  get('detailDate').textContent = weekday(selected)+' · '+solar(selected);
  get('detailText').textContent = lunarTitle(selected)+' · Năm Bính Ngọ';
  get('daily').textContent = inDay.length ? '' : 'Chưa có sự kiện trong ngày';
  get('upcoming').textContent = future.length ? '' : 'Chưa có sự kiện sắp tới';
  for (const event of [...inDay,...future]) {
    const row = button(event.title,()=>edit(event));
    row.className = 'item';
    if(event.day===selected) {
      get('daily').append(row);
      const line = document.createElement('p');
      line.textContent=event.title+' '+event.note;
      get('detailText').append(line);
    } else {
      const count = document.createElement('em');
      count.textContent='Còn '+(event.day-15)+' ngày';
      row.append(count);
      get('upcoming').append(row);
    }
  }
  get('all').className = filtered?'':'soft';
  get('filterDate').className = filtered?'soft':'';
  get('filterDate').textContent = solar(selected);
  get('list').replaceChildren();
  const term = get('search').value.trim().toLowerCase();
  for(const event of records) {
    if((filtered && selected!==event.day) || !(event.title+' '+event.note).toLowerCase().includes(term)) continue;
    const card = document.createElement('article');
    card.className='card';
    const title=document.createElement('b');
    title.textContent=event.title;
    const actions=document.createElement('div');
    actions.className='row';
    actions.append(button('Sửa',()=>edit(event)),button('Xóa',()=>{
      if(confirm('Xóa sự kiện “'+event.title+'”?')) {
        records.splice(records.indexOf(event),1);
        render();
      }
    }));
    card.append(title,solar(event.day)+' · Âm '+lunar(event.day)+'/2026',
      button('Thêm vào Google Calendar',()=>previewGoogle(event)),actions);
    get('list').append(card);
  }
  if(!get('list').childElementCount) get('list').textContent='Chưa có sự kiện phù hợp';
}
function filter(value) { filtered=value; render(); }
function edit(event=null) {
  current=event;
  get('formTitle').textContent=event?'Sửa sự kiện':'Thêm sự kiện';
  get('titleField').value=event?.title??'';
  get('kind').value=event?.kind??'Khác';
  get('calendarType').selectedIndex=event?.lunar?1:0;
  get('note').value=event?.note??'';
  eventDates(event?.day??selected);
  get('editor').showModal();
}
function options(element,day,reverse) {
  element.replaceChildren(...days.map(d=>new Option(reverse?lunar(d)+'/2026':solar(d),d)));
  element.value=day;
}
function eventDates(day=get('eventDate').value) {
  options(get('eventDate'),day,get('calendarType').selectedIndex===1);
}
get('eventForm').onsubmit=e=>{
  e.preventDefault();
  const title=get('titleField').value.trim();
  if(!title) return;
  const entry={title,day:Number(get('eventDate').value),kind:get('kind').value,note:get('note').value,lunar:get('calendarType').selectedIndex===1};
  if(current) Object.assign(current,entry); else records.push(entry);
  get('editor').close();
  get('search').value='';
  choose(entry.day);
};
function direction(reverse) {
  reversed=reverse;
  get('forward').className=reverse?'':'primary';
  get('reverse').className=reverse?'primary':'';
  get('inputLabel').textContent=reverse?'Nhập ngày âm lịch':'Nhập ngày dương lịch';
  options(get('dayInput'),selected,reverse);
  get('output').textContent=reverse?solar(selected)+' · '+weekday(selected):lunarTitle(selected)+' · Năm Bính Ngọ';
}
function showTool(id) {
  for(const name of ['events','convert','tools']) get(name).hidden=name!==id;
  get('heading').textContent={events:'Sự kiện',convert:'Đổi ngày',tools:'Tiện ích'}[id];
  get('aux').scrollIntoView({block:'nearest'});
}
function calc(offset) {
  const control=document.createElement(offset?'input':'select');
  if(offset) { control.type='number'; control.value=1; }
  else options(control,selected,false);
  const result=document.createElement('p');
  control.oninput=()=>{
    const d=Number(control.value);
    result.textContent=offset?(days.includes(selected+d)?solar(selected+d)+' · Âm '+lunar(selected+d)+'/2026':'Ngoài tháng mẫu'):Math.abs(selected-d)+' ngày';
  };
  get('calculation').replaceChildren(solar(selected),control,result);
  control.oninput();
}
function applyTheme() {
  const mode=get('theme').selectedIndex;
  document.body.classList.toggle('dark',mode===1 || (mode===2 && matchMedia('(prefers-color-scheme:dark)').matches));
}
function updateWidgets() {
  get('backing').hidden=!get('clearBg').checked;
  get('wall').className=['wall',get('clearBg').checked?'clear':'',get('contrast').checked?'contrast':'',
    get('bold').checked?'bold':'',['','black','white'][get('ink').selectedIndex]].join(' ');
}
function previewGoogle(event) {
  get('googleTitle').textContent=event.title;
  get('googleDate').textContent=solar(event.day)+' · Âm '+lunar(event.day)+'/2026';
  get('googleNote').textContent=event.note;
  get('allDay').checked=true;
  refreshTimes();
  get('googlePreview').showModal();
}
function refreshTimes() {
  const start=get('startTime').value, end=get('endTime').value;
  get('times').hidden=get('allDay').checked;
  const invalid=!start || !end || start===end;
  get('timeHint').textContent=invalid?'Chọn hai giờ khác nhau.':end<start?'Kết thúc vào ngày hôm sau':'';
  get('previewDone').disabled=false;
}
const exportDraft=button('Thêm vào Google Calendar',()=>{
  if(get('titleField').reportValidity()) previewGoogle({title:get('titleField').value,
    day:Number(get('eventDate').value),note:get('note').value});
});
exportDraft.type='button';
get('note').after(exportDraft);
choose(15);

const reminderToggle = document.getElementById("lunarReminder");
reminderToggle.checked = localStorage.getItem("lunarReminder") === "true";
reminderToggle.onchange = () => localStorage.setItem("lunarReminder", String(reminderToggle.checked));
