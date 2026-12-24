package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SeraphicGreatsword = card("Seraphic Greatsword") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +2/+2.\n" +
        "Whenever equipped creature attacks the player with the most life or tied for most life, create a " +
        "4/4 white Angel creature token with flying that's tapped and attacking that player.\n" +
        "Equip {4}"

    staticAbility {
        ability = ModifyStats(2, 2, Filters.EquippedCreature)
    }

    triggeredAbility {
        trigger = Triggers.attached.attacks(setOf(AttackPredicate.DefenderIsPlayer))
        triggerRestriction = Conditions.PlayerHasMostLife(Player.DefendingPlayer)
        effect = Effects.CreateToken(
            power = 4, toughness = 4,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Angel"),
            keywords = setOf(Keyword.FLYING), tapped = true, attacking = true,
            attackedPlayer = EffectTarget.PlayerRef(Player.DefendingPlayer),
            imageUri = "https://cards.scryfall.io/normal/front/f/7/f7c65b6a-9c63-4604-b7db-d75772799616.jpg?1783928590"
        )
    }

    equipAbility("{4}")

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "45"
        artist = "Craig J Spearing"
        flavorText = "Light as a feather. Sharp as an angel's wrath."
        imageUri = "https://cards.scryfall.io/normal/front/f/f/ff9b6e59-8e95-413d-825e-f1dc8874eaa9.jpg?1783928873"
        ruling("2020-11-10", "Seraphic Greatsword's triggered ability won't trigger if the equipped creature attacks a planeswalker controlled by the player with the most life.")
        ruling("2020-11-10", "Once the triggered ability triggers, it doesn't matter what happens to players' life totals before the ability resolves. You'll create an Angel token even if the player the equipped creature attacked doesn't have the most life as the ability resolves.")
        ruling("2020-11-10", "Although the Angel token created by the triggered ability is attacking, it was never declared as an attacking creature (for the purposes of abilities that trigger whenever a creature attacks, for example).")
    }
}
