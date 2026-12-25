package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OwlinSpiralmancer = card("Owlin Spiralmancer") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Bird Wizard"
    power = 3
    toughness = 4
    oracleText = "Flying, vigilance\n" +
        "Whenever you cast your first spell with {X} in its mana cost each turn, you may copy it. You may " +
        "choose new targets for the copy. (A copy of a permanent spell becomes a token.)"

    keywords(Keyword.FLYING, Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.you.castsNth(1, GameObjectFilter.Any.hasXInManaCost())
        effect = Effects.May(Effects.CopyTargetSpell(EffectTarget.TriggeringEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "22"
        artist = "Matheus Graef"
        flavorText = "\"I come up here to practice. You can see the entire Garden twisting reality. It's inspiring.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8e6266b5-9a02-4b06-b80c-048926a4eda7.jpg?1783903859"
        ruling("2026-03-20", "Any choices made when the spell resolves won't have been made yet when it's copied. Any such choices will be made separately when the copy resolves.")
        ruling("2026-03-20", "If you cast your first spell with {X} in its mana cost during a turn before Owlin Spiralmancer is on the battlefield, casting another spell with {X} in its mana cost later in the turn won't cause its last ability to trigger.")
        ruling("2026-03-20", "You can't choose to pay any additional costs for a copied spell. However, effects based on any additional costs that were paid for the original spell are copied as though those same costs were paid for the copy too.")
        ruling("2026-03-20", "The copy will have the same targets as the spell it's copying unless you choose new ones. You may change any number of the targets, including all of them or none of them. If, for one of the targets, you can't choose a new legal target, then it remains unchanged (even if the current target is illegal).")
        ruling("2026-03-20", "A resolving copy of a permanent spell becomes a token. That token isn't \"created\" and won't interact with abilities that care about tokens being created.")
        ruling("2026-03-20", "If a spell with a converge ability is copied, no mana was spent to cast the copy, so the number of colors of mana spent to cast the spell will be zero. The number of colors spent to cast the original spell is not copied.")
        ruling("2026-03-20", "If the copied spell divides damage or distributes counters among a number of targets, the division and number of targets can't be changed. If you choose new targets, you must choose the same number of targets.")
        ruling("2026-03-20", "The copy is created on the stack, so it's not \"cast.\" Abilities that trigger when a player casts a spell won't trigger.")
        ruling("2026-03-20", "If the spell that's copied has an X whose value was determined as it was cast, the copy has the same value of X.")
        ruling("2026-03-20", "If the spell that's copied is modal (that is, it says \"Choose one —\" or the like), the copy will have the same mode or modes. You can't choose different ones.")
    }
}
