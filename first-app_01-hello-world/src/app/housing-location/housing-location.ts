import { Component, input } from "@angular/core";
import { HousingLocationInfo } from "../housinglocation";
import { Router, RouterLink } from "@angular/router";

@Component({
  selector: "app-housing-location",
  imports: [RouterLink],
  template: `
    <section class="listing">
      <img
        class="listing-photo"
        [src]="housingLocation().photo"
        alt="Exterior photo of {{ housingLocation().name }}"
        crossorigin
      />
      <h2 class="listing-heading">{{ housingLocation().name }}</h2>
      <p class="listing-location">
        {{ housingLocation().city }}, {{ housingLocation().state }}, clicked: {{ housingLocation().clicked }}
      </p>
      <a [routerLink]="['/details', housingLocation().id]" (click)="incrementVisited.bind(this, housingLocation().id)">Learn More</a>
    </section>
  `,
  styleUrl: `./housing-location.css`,
})
export class HousingLocation {
  housingLocation = input.required<HousingLocationInfo>();
  incrementVisited = input.required<(id: number) => void>();
  router: Router = new Router()

  constructor() {
    // this.router.navigate()
  }
}
