import { Component, inject } from "@angular/core";
import { HousingLocation } from "../housing-location/housing-location";
import { HousingLocationInfo } from "../housinglocation";
import { HousingService } from "../housing-service";
@Component({
  selector: "app-home",
  imports: [HousingLocation],
  template: `
    <section>
      <form>
        <input type="text" placeholder="Filter by city" #filter />
        <button
          class="primary"
          type="button"
          (click)="filterResults(filter.value)"
        >
          Search
        </button>
      </form>
    </section>
    <section class="results">
      @for(housingLocation of filteredLocationList; track $index) {
      <app-housing-location
        [housingLocation]="housingLocation"
        [incrementVisited]="incrementVisited.bind(this, housingLocation.id)"
      ></app-housing-location>
      }
    </section>
  `,
  styleUrls: ["./home.scss"],
})
export class Home {
  housingService: HousingService = inject(HousingService);
  housingLocationList: HousingLocationInfo[] = [];
  filteredLocationList: HousingLocationInfo[] = [];
  idVisited: HousingDetailView = {};
  incrementVisited = (id: number): void => {
    console.log("clicked", id);
    this.filteredLocationList[id].clicked += 1;
  } 

  constructor() {
    this.housingService.getAllHousingLocations()
    .then(housingList => {
      console.log(housingList)
      this.housingLocationList = housingList;
      this.filteredLocationList = housingList;
    })
  }

  filterResults(text: string) {
    console.log(text);
    if (!text) {
      this.filteredLocationList = this.housingLocationList;
      return;
    }
    this.filteredLocationList = this.housingLocationList.filter(
      (housingLocation) =>
        housingLocation?.city.toLowerCase().includes(text.toLowerCase())
    );
  }
}

interface HousingDetailView {
  [id: string]: number
}
