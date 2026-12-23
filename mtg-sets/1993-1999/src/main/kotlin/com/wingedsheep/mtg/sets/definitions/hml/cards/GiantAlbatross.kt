package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GiantAlbatross = card("Giant Albatross") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Bird"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "When this creature dies, you may pay {1}{U}. If you do, for each creature that dealt damage to " +
        "this creature this turn, destroy that creature unless its controller pays 2 life. A creature " +
        "destroyed this way can't be regenerated."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.MayPay(
            cost = Effects.PayMana("{1}{U}"),
            then = Effects.Pipeline {
                val unpaid = collectFrom(Player.ActivePlayerFirst) {
                    collectFrom(GroupFilter(GameObjectFilter.Creature.youControl().dealtDamageToSourceThisTurn())) {
                        var declined: CollectionSlot? = null
                        run(
                            Effects.MayPay(
                                cost = Effects.PayLife(2),
                                then = Effects.Nothing,
                                otherwise = Effects.Pipeline { declined = storeEntity(name = "unpaid") },
                                descriptionOverride =
                                    "Pay 2 life to keep this creature, or destroy it without regeneration.",
                                subject = EffectTarget.IterationEntity
                            )
                        )
                        checkNotNull(declined)
                    }
                }
                destroy(unpaid, noRegenerate = true)
            }
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "27a"
        artist = "David A. Cherry"
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bce05870-74d3-43f1-92d0-dc1744c0138d.jpg?1783947298"
        ruling("2004-10-04", "The ability works no matter how it goes to the graveyard from the battlefield. It seeks out all creatures that damaged it during the turn and causes them to be destroyed.")
        ruling("2004-10-04", "The ability works even if the damage is redirected to the Albatross.")
        ruling("2004-10-04", "The ability is a triggered ability and is only put on the stack once just after this card goes to the graveyard.")
    }
}
