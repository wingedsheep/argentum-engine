package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BlackBoltInhumanKing = card("Black Bolt, Inhuman King") {
    manaCost = "{2}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Creature — Inhuman Noble Hero"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever you cast a noncreature spell, Black Bolt gets +2/+2 until end of turn.\n" +
        "Lethal Voice — Whenever Black Bolt becomes the target of a spell or ability an opponent controls, " +
        "destroy target nonland permanent that player controls."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Noncreature)
        effect = Effects.ModifyStats(2, 2, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.becomesTarget(byOpponent = true)
        val t = target(TargetFilter(GameObjectFilter.NonlandPermanent.controlledByTriggeringPlayer()))
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "76"
        artist = "Irvin Rodriguez"
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0d484566-6816-4535-a754-dbda8073ae73.jpg?1783903274"
    }
}
