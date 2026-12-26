package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Reborn Hero — Torment #14
 * {2}{W} · Creature — Human Soldier · 2/2
 *
 * Vigilance
 * Threshold — As long as there are seven or more cards in your graveyard, this creature has "When this
 * creature dies, you may pay {W}{W}. If you do, return this card to the battlefield under your control."
 *
 * Whether it had the ability is judged by the game right before it died (CR 603.10a), so neither it nor
 * anything that died with it counts toward the seven. The graveyard counted is that of the player who
 * controlled it, and that player gets the card back even if another player owns it. A card that has left
 * the graveyard by then is a new object and isn't returned (CR 400.7).
 */
val RebornHero = card("Reborn Hero") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 2
    toughness = 2
    oracleText = "Vigilance\n" +
        "Threshold — As long as there are seven or more cards in your graveyard, this creature has \"When " +
        "this creature dies, you may pay {W}{W}. If you do, return this card to the battlefield under your " +
        "control.\""

    keywords(Keyword.VIGILANCE)

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantTriggeredAbility(
                ability = grantedTriggeredAbility {
                    trigger = Triggers.self.dies()
                    effect = Effects.MayPay(
                        cost = Effects.PayMana("{W}{W}"),
                        then = Effects.PutOntoBattlefieldFromGraveyard(EffectTarget.Self, underYourControl = true),
                    )
                    description = "When this creature dies, you may pay {W}{W}. If you do, return this card to " +
                        "the battlefield under your control."
                },
                filter = GroupFilter.source(),
            ),
            condition = Conditions.CardsInGraveyardAtLeast(7),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Gary Ruddell"
        imageUri = "https://cards.scryfall.io/normal/front/b/4/b4acbc7f-c86e-4285-a66d-d7b03fe44377.jpg?1783945168"
        ruling(
            "2013-04-15",
            "You must already have seven or more cards in your graveyard before Reborn Hero is put into the " +
                "graveyard in order for its Threshold ability to trigger; you don't include Reborn Hero itself " +
                "in the count."
        )
    }
}
