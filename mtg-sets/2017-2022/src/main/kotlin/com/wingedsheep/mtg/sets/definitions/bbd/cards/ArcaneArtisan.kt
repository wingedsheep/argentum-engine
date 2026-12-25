package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val ArcaneArtisan = card("Arcane Artisan") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 0
    toughness = 3
    oracleText = "{2}{U}, {T}: Target player draws a card, then exiles a card from their hand. If a creature card " +
        "is exiled this way, that player creates a token that's a copy of that card.\n" +
        "When this creature leaves the battlefield, exile all tokens created with it at the beginning of " +
        "the next end step."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{U}"), Costs.Tap)
        target(Targets.Player)
        effect = Effects.ForEachPlayer(Player.TargetPlayer, Effects.DrawCards(1) then Effects.Pipeline {
            val hand = gather(CardSource.FromZone(Zone.HAND, Player.You))
            val chosen = chooseExactly(1, from = hand, prompt = "Choose a card to exile")
            exile(chosen)
            ifNotEmpty(chosen, GameObjectFilter.Creature.currentlyIn(Zone.EXILE)) {
                run(Effects.CreateTokenCopyOfTarget(chosen.asTarget, stampCreator = true))
            }
        })
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.CreateDelayedTrigger(
            step = Step.END,
            effect = Effects.Pipeline {
                exile(gather(CardSource.BattlefieldMatching(filter = GameObjectFilter.Any.createdBySource(), player = Player.Each)))
            },
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "33"
        artist = "Tommy Arnold"
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6b2441e0-06f6-4455-8fa8-a34c3e241a56.jpg?1783934867"
        ruling("2018-06-08", "If multiple Arcane Artisans are creating tokens, each will exile only the ones it created.")
        ruling("2018-06-08", "If a card in exile has {X} in its mana cost, X is considered to be 0.")
        ruling("2018-06-08", "If the card copied by the token had any “when [this permanent] enters the battlefield” abilities, then the token also has those abilities and will trigger them when it’s created. Similarly, any “as [this permanent] enters the battlefield” or “[this permanent] enters the battlefield with” abilities that the token has copied will also work.")
        ruling("2018-06-08", "If Arcane Artisan leaves the battlefield before its activated ability has resolved, the token that ability creates will still be exiled at the beginning of the next end step.")
        ruling("2018-06-08", "If any of those tokens have an ability that triggers at the beginning of the end step, that ability will trigger and resolve even if the token is exiled during the end step before that ability resolves.")
        ruling("2018-06-08", "If an effect such as that of Doubling Season causes Arcane Artisan’s first ability to create two tokens, its last ability will exile both of those tokens. However, if something becomes a copy of the token or creates a copy of that token later (such as Evil Twin or Cackling Counterpart), that copy won’t be exiled.")
    }
}
