package com.wingedsheep.mtg.sets.definitions.brc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AshnodTheUncaring = card("Ashnod the Uncaring") {
    manaCost = "{2}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Human Artificer"
    power = 1
    toughness = 4
    oracleText = "Deathtouch\n" +
        "Whenever you activate an ability of an artifact or creature that isn't a mana ability, if one or " +
        "more permanents were sacrificed to activate it, you may copy that ability. You may choose new " +
        "targets for the copy. (Sacrificing an artifact for mana to activate an ability doesn't count.)"

    keywords(Keyword.DEATHTOUCH)

    triggeredAbility {
        trigger = Triggers.you.activatesAbility(
            of = (GameObjectFilter.Artifact or GameObjectFilter.Creature).currentlyIn(Zone.BATTLEFIELD),
            requireSacrificeInCost = true
        )
        effect = Effects.May(Effects.CopyTargetSpellOrAbility(EffectTarget.TriggeringEntity))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "4"
        artist = "Kieran Yanner"
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a76e8ab8-33bf-4a5a-b6a2-7046301b6c31.jpg?1783919723"
        ruling("2022-10-14", "“Sacrificed to activate it” means that a permanent was sacrificed to pay the ability’s costs. Sacrificing an artifact, such as a Treasure token, to create mana that you used to pay an activation cost doesn’t count.")
    }
}
