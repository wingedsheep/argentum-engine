package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CollectionFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CorpseDance = card("Corpse Dance") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Buyback {2} (You may pay an additional {2} as you cast this spell. If you do, put this card into " +
        "your hand as it resolves.)\n" +
        "Return the top creature card of your graveyard to the battlefield. That creature gains haste " +
        "until end of turn. Exile it at the beginning of the next end step."

    keywordAbility(KeywordAbility.buyback("{2}"))

    spell {
        effect = Effects.Pipeline {
            val creatures = gather(Zone.GRAVEYARD, filter = GameObjectFilter.Creature)
            val top = filter(creatures, CollectionFilter.LastAdded)
            val returned = moveTracked(top, CardDestination.ToZone(Zone.BATTLEFIELD))
            ifNotEmpty(returned) {
                run(Effects.GrantKeyword(Keyword.HASTE, returned.asTarget))
                run(Effects.CreateDelayedTrigger(
                    step = Step.END,
                    watchedTarget = returned.asTarget,
                    effect = Effects.Exile(EffectTarget.TriggeringEntity)
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "116"
        artist = "Brian Snõddy"
        imageUri = "https://cards.scryfall.io/normal/front/7/6/76ae81ea-13e3-4ab8-b956-4c7b139a5e9c.jpg?1783946643"
        ruling("2008-04-01", "The effect only grants Haste until the end of the current turn. If the creature somehow manages to stick around until a later turn, it will no longer have Haste.")
        ruling("2004-10-04", "Corpse Dance only exiles the card if the card is still on the battlefield at the beginning of the end step.")
    }
}
