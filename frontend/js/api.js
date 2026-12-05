// Always send API traffic to XAMPP Apache; never resolve it against Live Server's origin.
const API = 'http://127.0.0.1/smart-irrigation/backend/php/api';
export async function request(endpoint, { method='GET', body, projectId, query={} }={}) {
  const params=new URLSearchParams({project_id:String(projectId||1),...query});
  const response=await fetch(`${API}/${endpoint}.php?${params}`,{method,headers:body?{'Content-Type':'application/json'}:{},body:body?JSON.stringify(body):undefined});
  let data;try{data=await response.json()}catch{throw new Error(`API returned an invalid response (${response.status}).`)}
  if(!response.ok)throw new Error(data.error||`Request failed (${response.status}).`);return data;
}
export const money=value=>`৳${Number(value||0).toLocaleString('en-BD',{minimumFractionDigits:0,maximumFractionDigits:2})}`;
export const number=value=>Number(value||0).toLocaleString('en-BD',{maximumFractionDigits:2});
