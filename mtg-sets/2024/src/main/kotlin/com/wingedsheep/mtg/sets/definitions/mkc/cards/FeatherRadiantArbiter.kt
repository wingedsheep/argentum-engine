package com.wingedsheep.mtg.sets.definitions.mkc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate

val FeatherRadiantArbiter = card("Feather, Radiant Arbiter") {
    manaCost = "{R}{W}{W}"
    colorIdentity = "WR"
    typeLine = "Legendary Creature — Angel"
    power = 4
    toughness = 3
    oracleText = "Flying, lifelink\n" +
        "Whenever you cast a noncreature spell that targets only Feather, you may choose any number of " +
        "other creatures that spell could target and pay {2} for each of those creatures. If you do, for " +
        "each of those creatures, copy that spell. The copy targets that creature. (Copies of permanent " +
        "spells become tokens.)"

    keywords(Keyword.FLYING, Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Noncreature, requires = setOf(SpellCastPredicate.TargetsOnlySource))
        effect = Effects.Pipeline {
            val options = runStoringCollection { Effects.GatherOtherPossibleTargets(GameObjectFilter.Creature, it) }
            val chosen = chooseAnyNumber(
                options, prompt = "Choose creatures to copy the spell for. Pay {2} for each.", useTargetingUI = true,
            )
            ifNotEmpty(chosen) {
                run(Effects.MayPay(
                    Effects.PayDynamicMana(chosen.count * 2),
                    Effects.CopyForEachOtherPossibleTarget(GameObjectFilter.Creature, among = chosen),
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "6"
        artist = "Dan Dos Santos"
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d763695b-c184-409d-962d-5aaf39a6264e.jpg?1783913055"
        ruling("2024-02-02", "Any choices made when the spell resolves won't have been made yet when it's copied. Any such choices will be made separately when the copy resolves.")
        ruling("2024-02-02", "You can't choose to pay any alternative or additional costs for the copies. However, effects based on any alternative or additional costs that were paid for the original spell are copied as though those same costs were paid for the copy.")
        ruling("2024-02-02", "Feather, Radiant Arbiter's ability triggers whenever you cast a noncreature spell that targets only Feather and no other object or player.")
        ruling("2024-02-02", "If the spell that's copied is modal (that is, it says \"Choose one —\" or the like), the copies will have the same mode. You can't choose different modes.")
        ruling("2024-02-02", "The token that a resolving copy of a permanent spell becomes isn't \"created\" and won't interact with abilities that care about tokens being created, such as that of Case of the Pilfered Proof.")
        ruling("2024-02-02", "If a permanent spell is copied, the copies are put onto the battlefield as a token as the spell resolves rather than putting the copy of the spell onto the battlefield. The rules that apply to a permanent spell becoming a permanent apply to a copy of a spell becoming a token.")
        ruling("2024-02-02", "The copies created by Feather, Radiant Arbiter's last ability are created on the stack, so they're not cast. Abilities that trigger when a player casts a spell (like Feather's own ability) won't trigger.")
        ruling("2024-02-02", "If the spell that's copied has an X whose value was determined as it was cast, the copies have the same value of X.")
        ruling("2024-02-02", "You control all the copies, and you choose the order the copies are put on the stack. The original spell will be on the stack beneath those copies and will resolve last.")
        ruling("2024-02-02", "If you cast a noncreature spell that has multiple targets, but it's targeting Feather, Radiant Arbiter with all of them, Feather's last ability will trigger. In that case, each of those copies will also only target one of the chosen creatures.")
    }
}
