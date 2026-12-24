package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GerrardWeatherlightHero = card("Gerrard, Weatherlight Hero") {
    manaCost = "{2}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Legendary Creature — Human Soldier"
    power = 3
    toughness = 3
    oracleText = "First strike\n" +
        "When Gerrard dies, exile it and return to the battlefield all artifact and creature cards in your " +
        "graveyard that were put there from the battlefield this turn."

    keywords(Keyword.FIRST_STRIKE)

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.Move(EffectTarget.Self, Zone.EXILE, fromZone = Zone.GRAVEYARD) then Effects.Pipeline {
            val cards = gather(CardSource.FromZone(
                Zone.GRAVEYARD, Player.You, GameObjectFilter.CreatureOrArtifact.putIntoGraveyardFromBattlefieldThisTurn(),
            ))
            move(cards, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Zack Stella"
        flavorText = "Gerrard's final act ensured his legacy would never die."
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c835a37a-776a-44ef-a252-4af1f31bf0b3.jpg?1783932799"
        ruling("2019-08-23", "Gerrard's triggered ability returns artifact and creature cards even if they were put into your graveyard while Gerrard wasn't on the battlefield, so long as they were put there this turn.")
        ruling("2019-08-23", "Permanent spells that were countered earlier in the turn never entered the battlefield, so they won't be returned by Gerrard's ability. ")
        ruling("2019-08-23", "Gerrard's triggered ability returns artifact and creature cards even if Gerrard leaves your graveyard before you can exile it.")
        ruling("2019-08-23", "If Gerrard is your commander and you can exile it from your graveyard as its triggered ability resolves, you'll still be able to put it into the command zone after you return your artifact and creature cards to the battlefield.")
    }
}
