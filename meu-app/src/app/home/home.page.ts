import { NgIf } from '@angular/common';
import { Component } from '@angular/core';
import {
  IonButton,
  IonCard,
  IonCardContent,
  IonContent,
  IonHeader,
  IonSpinner,
  IonText,
  IonTitle,
  IonToolbar,
} from '@ionic/angular/standalone';
import { KMPRouter } from '../../plugins/kmp-router/kmp-router.plugin';

@Component({
  selector: 'app-home',
  templateUrl: 'home.page.html',
  styleUrls: ['home.page.scss'],
  imports: [NgIf, IonHeader, IonToolbar, IonTitle, IonContent, IonCard, IonCardContent, IonButton, IonSpinner, IonText],
})
export class HomePage {
  isOpeningKmp = false;
  navigationResult = 'Nenhuma navegação executada ainda.';

  async openKmpScreen() {
    this.isOpeningKmp = true;
    this.navigationResult = 'Abrindo a tela KMP...';

    try {
      const result = await KMPRouter.navigateTo({
        route: '/kmp-home',
        params: {
          source: 'ionic-home',
          timestamp: Date.now(),
        },
      });

      if (result.completed) {
        this.navigationResult = result.data
          ? `Retorno do KMP: ${JSON.stringify(result.data, null, 2)}`
          : 'Retorno do KMP sem dados extras.';
        return;
      }

      this.navigationResult = 'A tela KMP foi fechada sem retorno.';
    } catch (error) {
      this.navigationResult = `Falha ao abrir o KMP: ${this.formatError(error)}`;
    } finally {
      this.isOpeningKmp = false;
    }
  }

  private formatError(error: unknown): string {
    if (error instanceof Error) {
      return error.message;
    }

    return typeof error === 'string' ? error : 'erro desconhecido';
  }
}
