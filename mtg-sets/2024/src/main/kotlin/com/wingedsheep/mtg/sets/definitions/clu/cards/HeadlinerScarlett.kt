package com.wingedsheep.mtg.sets.definitions.clu.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val HeadlinerScarlett = card("Headliner Scarlett") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Warlock"
    power = 3
    toughness = 3
    oracleText = "Haste\n" +
        "When Headliner Scarlett enters, creatures target player controls can't block this turn.\n" +
        "At the beginning of your upkeep, exile the top card of your library face down. You may look at and play that card this turn."

    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(Targets.Player)
        effect = Effects.CantBlockGroup(GroupFilter(GameObjectFilter.Creature.targetPlayerControls(t)))
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1, Player.You))
            move(top, CardDestination.ToZone(Zone.EXILE), faceDown = FaceDownMode.HIDDEN, lookableInExile = true)
            run(Effects.GrantMayPlayFromExile(top))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "4"
        artist = "Heonhwa"
        imageUri = "https://cards.scryfall.io/normal/front/b/e/be77b98a-dd79-477c-8ab2-7ebf5637a89e.jpg?1783912584"
        ruling("2024-02-02", "You pay all costs and follow all normal timing rules for a card played this way. For example, if the exiled card is a land card, you may play it only during your main phase while the stack is empty.")
        ruling("2024-02-02", "If Headliner Scarlett leaves the battlefield, the effect allowing you to look at and play the exiled card continues to apply for the rest of the turn.")
        ruling("2024-02-02", "Once the turn ends, you can't look at or play the card exiled with Headliner Scarlett that turn. It remains face down in exile, and no one can look at it.")
    }
}
