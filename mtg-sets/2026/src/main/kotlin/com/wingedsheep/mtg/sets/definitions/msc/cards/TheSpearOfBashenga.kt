package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.PlayerDesignation
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.conditions.PlayerHasDesignation
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheSpearOfBashenga = card("The Spear of Bashenga") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Artifact — Equipment"
    oracleText = "When The Spear of Bashenga enters, if there is no monarch, you become the monarch.\n" +
        "Equipped creature gets +2/+2 and has vigilance.\n" +
        "Whenever equipped creature attacks the monarch, destroy target tapped nonland permanent that " +
        "player controls.\n" +
        "Equip {2}"

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.Not(Conditions.Any(Conditions.YouAreTheMonarch, Conditions.AnOpponentIsTheMonarch))
        effect = Effects.BecomeMonarch()
    }

    staticAbility {
        ability = ModifyStats(2, 2, Filters.EquippedCreature)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.VIGILANCE, Filters.EquippedCreature)
    }

    triggeredAbility {
        trigger = Triggers.attached.attacks()
        triggerRestriction = Conditions.All(
            Conditions.TargetMatchesFilter(GameObjectFilter.Creature.attackingPlayer(EffectTarget.PlayerRef(Player.DefendingPlayer)), EffectTarget.EquippedCreature),
            PlayerHasDesignation(Player.DefendingPlayer, PlayerDesignation.MONARCH)
        )
        val t = target(TargetFilter(GameObjectFilter.NonlandPermanent.tapped().defendingPlayerControls()))
        effect = Effects.Destroy(t)
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Michael Machira"
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b8cc0703-f626-4d42-90bb-1a26e331a9de.jpg?1796744863"
    }
}
