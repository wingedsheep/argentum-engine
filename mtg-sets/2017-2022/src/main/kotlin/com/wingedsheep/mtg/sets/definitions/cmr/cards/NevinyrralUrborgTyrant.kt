package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantHexproofFromToGroup
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.references.Player

val NevinyrralUrborgTyrant = card("Nevinyrral, Urborg Tyrant") {
    manaCost = "{3}{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Legendary Creature — Zombie Wizard"
    power = 3
    toughness = 6
    oracleText = "Hexproof from artifacts, creatures, and enchantments\n" +
        "When Nevinyrral enters, create a tapped 2/2 black Zombie creature token for each creature that " +
        "died this turn.\n" +
        "When Nevinyrral dies, you may pay {1}. When you do, destroy all artifacts, creatures, and " +
        "enchantments."

    staticAbility {
        ability = GrantHexproofFromToGroup(ProtectionScope.CardType("Artifact"), GroupFilter.source())
    }

    staticAbility {
        ability = GrantHexproofFromToGroup(ProtectionScope.CardType("Creature"), GroupFilter.source())
    }

    staticAbility {
        ability = GrantHexproofFromToGroup(ProtectionScope.CardType("Enchantment"), GroupFilter.source())
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 2, toughness = 2,
            colors = setOf(Color.BLACK),
            creatureTypes = setOf("Zombie"),
            tapped = true, count = DynamicAmounts.creaturesDiedThisTurn(Player.Each),
            imageUri = "https://cards.scryfall.io/normal/front/3/d/3d13fb9e-6906-47d3-b22d-c8817b2403b3.jpg?1783925228"
        )
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.ReflexiveTrigger(
            action = Effects.PayMana("{1}"),
            reflexiveEffect = Effects.DestroyAll(GameObjectFilter.CreatureOrArtifact or GameObjectFilter.Enchantment),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "287"
        artist = "Yongjae Choi"
        imageUri = "https://cards.scryfall.io/normal/front/7/3/73255848-3112-4508-a66a-d3101a53057e.jpg?1783928769"
        ruling("2020-11-10", "Nevinyrral can't be the target of artifact, creature, or enchantment spells your opponents control. (This is mostly Auras, but also includes mutating creature spells.) Nevinyrral can't be the target of abilities of artifacts, creatures, or enchantments your opponents control. Nevinyrral also can't be the target of abilities of artifact, creature, or enchantment cards in zones other than the battlefield if those abilities are controlled by an opponent.")
        ruling("2020-11-10", "If you choose to pay {1} for the last ability, a second triggered ability triggers. Players may respond to that reflexive triggered ability before artifacts, creatures, and enchantments are destroyed.")
    }
}
