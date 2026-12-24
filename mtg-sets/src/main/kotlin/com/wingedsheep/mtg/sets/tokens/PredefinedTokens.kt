package com.wingedsheep.mtg.sets.tokens

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.CardDefinition.Companion.doubleFacedPermanent
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.CanOnlyBlockCreaturesWith
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.GrantWard
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.SetBasePowerToughnessStatic
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.BecomeCreatureEffect
import com.wingedsheep.sdk.scripting.effects.ManaRestriction
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.effects.TransformEffect
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.values.ManaColorSet
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Predefined token CardDefinitions.
 *
 * These are registered in the CardRegistry so that the engine can look up token abilities
 * by name (e.g., "Treasure" → its mana ability). The unified [CreatePredefinedTokenExecutor]
 * creates entities with a matching `name` field, and the engine resolves abilities via
 * `cardRegistry.getCard(name)`.
 *
 * To add a new predefined token type, define it here and add a facade method to `Effects.kt`.
 */
object PredefinedTokens {

    /**
     * Eldrazi Spawn token — a 0/1 colorless Eldrazi creature with:
     * "Sacrifice this creature: Add {C}."
     * Created by Kozilek's Command, Malevolent Rumble, Drowner of Truth, and others.
     */
    val EldraziSpawn = card("Eldrazi Spawn") {
        typeLine = "Creature — Eldrazi Spawn"
        oracleText = "Sacrifice this token: Add {C}."
        power = 0
        toughness = 1

        activatedAbility {
            cost = Costs.SacrificeSelf
            effect = Effects.AddColorlessMana(1)
            manaAbility = true
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/e/0/e0e3826c-3c85-4910-bd6c-04894ea328d0.jpg?1783941948"
            artist = "Aleksi Briclot"
        }
    }

    /**
     * Treasure token — an artifact with:
     * "{T}, Sacrifice this artifact: Add one mana of any color."
     */
    val Treasure = card("Treasure") {
        typeLine = "Artifact - Treasure"
        oracleText = "{T}, Sacrifice this token: Add one mana of any color."

        activatedAbility {
            cost = Costs.Composite(
                Costs.Tap,
                Costs.SacrificeSelf
            )
            effect = Effects.AddAnyColorMana(1)
            manaAbility = true
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/4/8/4837a3f1-ca7f-41e5-a5d1-729c8495b0e8.jpg?1771590279"
        }
    }

    /**
     * Gold token — an artifact with "Sacrifice this token: Add one mana of any color." Unlike a
     * Treasure it needs no tap, so a Gold token that entered this turn can still be sacrificed.
     * Created by `Effects.CreateGold()` (Curse of Opulence).
     */
    val Gold = card("Gold") {
        typeLine = "Artifact — Gold"
        oracleText = "Sacrifice this token: Add one mana of any color."

        activatedAbility {
            cost = Costs.SacrificeSelf
            effect = Effects.AddAnyColorMana(1)
            manaAbility = true
            description = "Sacrifice this token: Add one mana of any color."
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/9/b/9b180a33-65ef-43b3-b969-f603b1fc23fb.jpg?1783935826"
        }
    }

    /**
     * Etherium Cell — the colorless artifact token of Tezzeret the Schemer's +1:
     * "{T}, Sacrifice this artifact: Add one mana of any color." Like a Lotus it has no subtype,
     * only the name — it is *not* a Treasure, so "Treasure you control" never counts it.
     */
    val EtheriumCell = card("Etherium Cell") {
        typeLine = "Artifact"
        oracleText = "{T}, Sacrifice this artifact: Add one mana of any color."

        activatedAbility {
            cost = Costs.Composite(Costs.Tap, Costs.SacrificeSelf)
            effect = Effects.AddAnyColorMana(1)
            manaAbility = true
            description = "{T}, Sacrifice this artifact: Add one mana of any color."
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/9/6/9616ca53-ea6a-4fc1-8e01-94e0fb47e5ed.jpg?1783936711"
            artist = "Craig J Spearing"
        }
    }

    /**
     * Meteorite token — a colorless artifact (Roxanne, Starfall Savant) with:
     * "When this token enters, it deals 2 damage to any target." and
     * "{T}: Add one mana of any color."
     */
    val Meteorite = card("Meteorite") {
        typeLine = "Artifact"
        oracleText = "When this token enters, it deals 2 damage to any target.\n" +
            "{T}: Add one mana of any color."

        triggeredAbility {
            trigger = Triggers.self.enters()
            val anyTarget = target(Targets.Any)
            effect = Effects.DealDamage(2, anyTarget, damageSource = EffectTarget.Self)
            description = "When this token enters, it deals 2 damage to any target."
        }

        activatedAbility {
            cost = Costs.Tap
            effect = Effects.AddAnyColorMana(1)
            manaAbility = true
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/0/0/00b41ca9-0bf0-41fc-af65-854e602ee007.jpg?1712317015"
            artist = "Ina Wong"
        }
    }

    /**
     * Food token — an artifact with:
     * "{2}, {T}, Sacrifice this artifact: You gain 3 life."
     */
    val Food = card("Food") {
        typeLine = "Artifact - Food"
        oracleText = "{2}, {T}, Sacrifice this token: You gain 3 life."

        activatedAbility {
            cost = Costs.Composite(
                Costs.Mana("{2}"),
                Costs.Tap,
                Costs.SacrificeSelf
            )
            effect = Effects.GainLife(3)
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/0/d/0dce2241-e58b-41d4-b57c-9794fc8ee004.jpg?1721425221"
        }
    }

    /**
     * Banana — the colorless artifact token of Kibo, Uktabi Prince (J22):
     * "{T}, Sacrifice this token: Add {R} or {G}. You gain 2 life." No subtype, only the name.
     * Still a mana ability with the life-gain rider — it doesn't target (CR 605.1a).
     * Scryfall has no Banana token printing, so it borrows Kibo's own card art.
     */
    val Banana = card("Banana") {
        typeLine = "Artifact"
        oracleText = "{T}, Sacrifice this token: Add {R} or {G}. You gain 2 life."

        activatedAbility {
            cost = Costs.Composite(Costs.Tap, Costs.SacrificeSelf)
            effect = Effects.AddManaOfChoice(
                ManaColorSet.Specific(setOf(Color.RED, Color.GREEN))
            ) then Effects.GainLife(2)
            manaAbility = true
            timing = TimingRule.ManaAbility
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/8/b/8b71345a-c3e8-4b35-beb7-6347e41d7626.jpg?1783919180"
        }
    }

    /**
     * Blood token — an artifact with:
     * "{1}, {T}, Discard a card, Sacrifice this artifact: Draw a card."
     */
    val Blood = card("Blood") {
        typeLine = "Artifact — Blood"
        oracleText = "{1}, {T}, Discard a card, Sacrifice this token: Draw a card."

        activatedAbility {
            cost = Costs.Composite(
                Costs.Mana("{1}"),
                Costs.Tap,
                Costs.DiscardCard,
                Costs.SacrificeSelf
            )
            effect = Effects.DrawCards(1)
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/9/2/92a3afe7-bd9f-43f9-adc3-4819e60dc7a5.jpg?1743236443"
        }
    }

    /**
     * Clue token — an artifact with:
     * "{2}, Sacrifice this token: Draw a card."
     * Created by the Investigate keyword action ([Effects.Investigate]) and by "create a Clue token" ([Effects.CreateClue]).
     */
    val Clue = card("Clue") {
        typeLine = "Artifact — Clue"
        oracleText = "{2}, Sacrifice this token: Draw a card."

        activatedAbility {
            cost = Costs.Composite(
                Costs.Mana("{2}"),
                Costs.SacrificeSelf
            )
            effect = Effects.DrawCards(1)
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/7/6/764a906c-8b27-4ffa-bdc3-7825c6919d3e.jpg?1712316807"
        }
    }

    /**
     * Shard token — a colorless Enchantment — Shard with:
     * "{2}, Sacrifice this enchantment: Scry 1, then draw a card."
     * Created by Niko, Light of Hope ([Effects.CreateShard]). The Clue token's enchantment cousin
     * (Scry 1 then draw, rather than just draw).
     */
    val Shard = card("Shard") {
        typeLine = "Enchantment — Shard"
        oracleText = "{2}, Sacrifice this token: Scry 1, then draw a card."

        activatedAbility {
            cost = Costs.Composite(
                Costs.Mana("{2}"),
                Costs.SacrificeSelf
            )
            effect = Effects.Scry(1) then Effects.DrawCards(1)
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/6/a/6a198942-049c-4537-b5b1-d35df32d45d5.jpg?1726236836"
        }
    }

    /**
     * Lander token — an artifact with:
     * "{2}, {T}, Sacrifice this token: Search your library for a basic land card,
     * put it onto the battlefield tapped, then shuffle."
     */
    val Lander = card("Lander") {
        typeLine = "Artifact - Lander"
        oracleText = "{2}, {T}, Sacrifice this token: Search your library for a basic land card, put it onto the battlefield tapped, then shuffle."

        activatedAbility {
            cost = Costs.Composite(
                Costs.Mana("{2}"),
                Costs.Tap,
                Costs.SacrificeSelf
            )
            effect = Patterns.Library.searchLibrary(
                filter = GameObjectFilter.BasicLand,
                count = 1,
                destination = SearchDestination.BATTLEFIELD,
                entersTapped = true,
                shuffleAfter = true
            )
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/8/5/85ef1950-219f-401b-8ff5-914f9aaec122.jpg?1752946491"
            artist = "Jorge Jacinto"
            collectorNumber = "8"
        }
    }

    /**
     * "Just One Glass" — a named Food token created by Sekshaas, Early Sleeper.
     * Functionally identical to a Food token, but with custom name and art.
     */
    val JustOneGlass = card("Just One Glass") {
        typeLine = "Artifact - Food"
        oracleText = "{2}, {T}, Sacrifice this token: You gain 3 life."

        activatedAbility {
            cost = Costs.Composite(
                Costs.Mana("{2}"),
                Costs.Tap,
                Costs.SacrificeSelf
            )
            effect = Effects.GainLife(3)
        }

        metadata {
            imageUri = "/images/custom/just-one-glass.jpeg"
        }
    }

    val Rock = card("Rock") {
        typeLine = "Artifact — Equipment"
        oracleText = "Equipped creature has '{1}, {T}, Sacrifice Rock: This creature deals 2 damage to any target.'\nEquip {1}"

        staticAbility {
            ability = GrantActivatedAbility(
                ability = grantedActivatedAbility {
                    cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap, Costs.SacrificeGrantingPermanent)
                    val recipient = target(Targets.Any)
                    effect = Effects.DealDamage(2, recipient)
                },
                filter = Filters.EquippedCreature,
            )
        }
        equipAbility("{1}")

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/6/6/661cbde4-9444-4259-b2cf-7c8f9814a071.jpg?1783928585"
        }
    }

    /**
     * Sword token — a colorless Equipment artifact with:
     * "Equipped creature gets +1/+1" and equip {2}.
     * Created by Blacksmith's Talent.
     */
    val Sword = card("Sword") {
        typeLine = "Artifact — Equipment"
        oracleText = "Equipped creature gets +1/+1.\n" +
            "Equip {2}"

        staticAbility {
            ability = ModifyStats(+1, +1, Filters.EquippedCreature)
        }

        equipAbility("{2}")

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/b/b/bb1e78e6-a9e7-48a4-9231-61fb331c5837.jpg?1721426299"
        }
    }

    val StoneforgedBlade = card("Stoneforged Blade") {
        typeLine = "Artifact — Equipment"
        oracleText = "Indestructible\nEquipped creature gets +5/+5 and has double strike.\nEquip {0}"

        keywords(Keyword.INDESTRUCTIBLE)
        staticAbility { ability = ModifyStats(5, 5, Filters.EquippedCreature) }
        staticAbility { ability = GrantKeyword(Keyword.DOUBLE_STRIKE, Filters.EquippedCreature) }
        equipAbility("{0}")

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/5/9/59a00cac-53ae-46ad-8468-e6d1db40b266.jpg?1783938792"
        }
    }

    /**
     * Neuroflux Heirloom — a colorless Equipment artifact token with:
     * "Equipped creature gets +1/+1" and equip {2}. The Sword shape under Star Trek's name;
     * created (and attached) by Gwyndala, the Progeny.
     */
    val NeurofluxHeirloom = card("Neuroflux Heirloom") {
        typeLine = "Artifact — Equipment"
        oracleText = "Equipped creature gets +1/+1.\n" +
            "Equip {2}"

        staticAbility {
            ability = ModifyStats(+1, +1, Filters.EquippedCreature)
        }

        equipAbility("{2}")

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/d/8/d811c3c3-6b5b-4b42-be4f-0a455313ccd3.jpg?1793364366"
            artist = "David Frasheski"
        }
    }

    /**
     * Cragflame — a legendary colorless Equipment artifact token with:
     * "Equipped creature gets +1/+1 and has vigilance, trample, and haste" and equip {2}.
     * Created by Mabel, Heir to Cragflame.
     */
    val Cragflame = card("Cragflame") {
        typeLine = "Legendary Artifact — Equipment"
        oracleText = "Equipped creature gets +1/+1 and has vigilance, trample, and haste.\n" +
            "Equip {2}"

        staticAbility {
            ability = ModifyStats(+1, +1, Filters.EquippedCreature)
        }

        staticAbility {
            ability = GrantKeyword(Keyword.VIGILANCE, Filters.EquippedCreature)
        }

        staticAbility {
            ability = GrantKeyword(Keyword.TRAMPLE, Filters.EquippedCreature)
        }

        staticAbility {
            ability = GrantKeyword(Keyword.HASTE, Filters.EquippedCreature)
        }

        equipAbility("{2}")

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/c/7/c76fa1c6-6000-47b2-9188-9c15b2c73f8f.jpg?1721431172"
        }
    }

    /**
     * Icingdeath, Frost Tongue — a legendary white Equipment artifact token with
     * "Equipped creature gets +2/+0," "Whenever equipped creature attacks, tap target creature
     * defending player controls," and equip {2}. Created by Icingdeath, Frost Tyrant.
     * White from its color indicator (CR 204), like [Frog].
     */
    val IcingdeathFrostTongue = card("Icingdeath, Frost Tongue") {
        typeLine = "Legendary Artifact — Equipment"
        oracleText = "Equipped creature gets +2/+0.\n" +
            "Whenever equipped creature attacks, tap target creature defending player controls.\n" +
            "Equip {2}"
        colorIdentity = "W"

        staticAbility {
            ability = ModifyStats(+2, +0, Filters.EquippedCreature)
        }

        triggeredAbility {
            trigger = Triggers.attached.attacks()
            val creature = target(TargetFilter.Creature.defendingPlayerControls())
            effect = Effects.Tap(creature)
        }

        equipAbility("{2}")

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/a/9/a9c981c9-3376-4f6e-b30d-859e5fc7347e.jpg?1783926347"
        }
    }

    /**
     * Mutavault — a Land token with:
     * "{T}: Add {C}."
     * "{1}: This token becomes a 2/2 creature with all creature types until end of turn.
     *  It's still a land."
     * Created by Mutable Explorer.
     */
    val Mutavault = card("Mutavault") {
        typeLine = "Land — Mutavault"
        oracleText = "{T}: Add {C}.\n" +
            "{1}: This token becomes a 2/2 creature with all creature types until end of turn. It's still a land."

        activatedAbility {
            cost = Costs.Tap
            effect = Effects.AddColorlessMana(1)
            manaAbility = true
            timing = TimingRule.ManaAbility
        }

        activatedAbility {
            cost = Costs.Mana("{1}")
            effect = BecomeCreatureEffect(
                target = EffectTarget.Self,
                power = DynamicAmount.Fixed(2),
                toughness = DynamicAmount.Fixed(2),
                keywords = setOf(Keyword.CHANGELING)
            )
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/3/d/3d2f5d31-a1c6-465f-b518-b40acdfab8aa.jpg?1767955820"
        }
    }

    /**
     * Sorcerer Role — Enchantment — Aura Role token created by Spellbook Vendor and others.
     * "Enchanted creature gets +1/+1. Whenever enchanted creature attacks, scry 1."
     */
    val SorcererRole = card("Sorcerer Role") {
        typeLine = "Enchantment — Aura Role"
        oracleText = "Enchant creature\nEnchanted creature gets +1/+1 and has \"Whenever this creature attacks, scry 1.\""

        auraTarget = TargetObject(filter = TargetFilter.Creature)

        staticAbility {
            ability = ModifyStats(+1, +1, Filters.EnchantedCreature)
        }

        triggeredAbility {
            trigger = Triggers.attached.attacks()
            effect = Patterns.Library.scry(1)
        }

        metadata {
            // "Monster // Sorcerer" flip token: the single image shows Monster upright; Sorcerer is
            // the bottom face and reads upside-down, so rotate 180° to display it correctly.
            imageUri = "https://cards.scryfall.io/normal/front/6/b/6b8a810b-8538-41c3-a792-dbd1a1845faa.jpg?1694737457"
            imageRotation = 180
            artist = "Rovina Cai"
        }
    }

    val MarkOfTheRani = card("Mark of the Rani") {
        typeLine = "Enchantment — Aura"
        colorIndicator = "R"
        oracleText = "Enchant creature\nEnchanted creature gets +2/+2 and is goaded."
        auraTarget = TargetObject(filter = TargetFilter.Creature)

        staticAbility { ability = ModifyStats(2, 2, Filters.EnchantedCreature) }
        staticAbility { ability = com.wingedsheep.sdk.scripting.Goaded() }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/7/a/7a4c1206-c36f-4fb4-9014-e8a822c97085.jpg?1783914716"
        }
    }

    val VirtuousRole = card("Virtuous Role") {
        typeLine = "Enchantment — Aura Role"
        oracleText = "Enchant creature\nEnchanted creature gets +1/+1 for each enchantment you control."
        auraTarget = TargetObject(filter = TargetFilter.Creature)

        staticAbility {
            val bonus = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Enchantment).count()
            ability = GrantDynamicStats(Filters.EnchantedCreature, bonus, bonus)
        }

        metadata {
            // Virtuous is the lower face of Monster // Virtuous.
            imageUri = "https://cards.scryfall.io/normal/front/2/7/27927100-2587-4e05-9957-eb183d46c1f0.jpg?1783914994"
            imageRotation = 180
            artist = "Rovina Cai"
        }
    }

    /**
     * Monster Role — Enchantment — Aura Role token (Wilds of Eldraine).
     * "Enchanted creature gets +1/+1 and has trample."
     */
    val MonsterRole = card("Monster Role") {
        typeLine = "Enchantment — Aura Role"
        oracleText = "Enchant creature\nEnchanted creature gets +1/+1 and has trample."

        auraTarget = TargetObject(filter = TargetFilter.Creature)

        staticAbility {
            ability = ModifyStats(+1, +1, Filters.EnchantedCreature)
        }

        staticAbility {
            ability = GrantKeyword(Keyword.TRAMPLE, Filters.EnchantedCreature)
        }

        metadata {
            // "Monster // Sorcerer" flip token: Monster is the upright (front) face — no rotation.
            imageUri = "https://cards.scryfall.io/normal/front/6/b/6b8a810b-8538-41c3-a792-dbd1a1845faa.jpg?1694737457"
            artist = "Rovina Cai"
        }
    }

    /**
     * Royal Role — Enchantment — Aura Role token (Wilds of Eldraine).
     * "Enchanted creature gets +1/+1 and has ward {1}."
     */
    val RoyalRole = card("Royal Role") {
        typeLine = "Enchantment — Aura Role"
        oracleText = "Enchant creature\nEnchanted creature gets +1/+1 and has ward {1}."

        auraTarget = TargetObject(filter = TargetFilter.Creature)

        staticAbility {
            ability = ModifyStats(+1, +1, Filters.EnchantedCreature)
        }

        staticAbility {
            ability = GrantWard(WardCost.Mana("{1}"))
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/c/f/cff8ef48-2988-4d21-837e-01f1459e07c5.jpg?1782732082"
            artist = "Rovina Cai"
        }
    }

    /**
     * Cursed Role — Enchantment — Aura Role token (Wilds of Eldraine).
     * "Enchanted creature has base power and toughness 1/1."
     */
    val CursedRole = card("Cursed Role") {
        typeLine = "Enchantment — Aura Role"
        oracleText = "Enchant creature\nEnchanted creature has base power and toughness 1/1."

        auraTarget = TargetObject(filter = TargetFilter.Creature)

        staticAbility {
            ability = SetBasePowerToughnessStatic(1, 1)
        }

        metadata {
            // "Wicked // Cursed" flip token: the single image shows Wicked upright; Cursed is the
            // bottom face and reads upside-down, so rotate 180° to display it correctly.
            imageUri = "https://cards.scryfall.io/normal/front/a/9/a9b7040e-cd24-42cc-b043-9af8c557da6a.jpg?1782732081"
            imageRotation = 180
            artist = "Rovina Cai"
        }
    }

    /**
     * Wicked Role — Enchantment — Aura Role token (Wilds of Eldraine).
     * "Enchanted creature gets +1/+1. When this Role is put into a graveyard, each opponent loses 1 life."
     */
    val WickedRole = card("Wicked Role") {
        typeLine = "Enchantment — Aura Role"
        oracleText = "Enchant creature\nEnchanted creature gets +1/+1.\n" +
            "When this Role is put into a graveyard, each opponent loses 1 life."

        auraTarget = TargetObject(filter = TargetFilter.Creature)

        staticAbility {
            ability = ModifyStats(+1, +1, Filters.EnchantedCreature)
        }

        // The Role leaving the battlefield for the graveyard — destroyed, sacrificed, replaced by
        // another Role, or falling off as its creature leaves — drains each opponent for 1.
        triggeredAbility {
            trigger = Triggers.self.dies()
            effect = Effects.LoseLife(1, EffectTarget.PlayerRef(Player.EachOpponent))
        }

        metadata {
            // "Wicked // Cursed" flip token: Wicked is the upright (front) face — no rotation.
            imageUri = "https://cards.scryfall.io/normal/front/a/9/a9b7040e-cd24-42cc-b043-9af8c557da6a.jpg?1782732081"
            artist = "Rovina Cai"
        }
    }

    /**
     * Young Hero Role — Enchantment — Aura Role token (Wilds of Eldraine).
     * "Enchanted creature has 'Whenever this creature attacks, if its toughness is 3 or less,
     *  put a +1/+1 counter on it.'"
     */
    val YoungHeroRole = card("Young Hero Role") {
        typeLine = "Enchantment — Aura Role"
        oracleText = "Enchant creature\nEnchanted creature has \"Whenever this creature attacks, " +
            "if its toughness is 3 or less, put a +1/+1 counter on it.\""

        auraTarget = TargetObject(filter = TargetFilter.Creature)

        // The granted ability is modeled as an ATTACHED-bound trigger on the Role watching its
        // enchanted creature attack; the intervening-if re-checks the toughness at resolution (CR 603.4).
        triggeredAbility {
            trigger = Triggers.attached.attacks()
            interveningIf = Conditions.EntityMatches(
                EffectTarget.TriggeringEntity,
                GameObjectFilter.Creature.toughnessAtMost(3)
            )
            effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.TriggeringEntity)
        }

        metadata {
            // "Royal // Young Hero" flip token: Young Hero is the bottom face — rotate 180°.
            imageUri = "https://cards.scryfall.io/normal/front/c/f/cff8ef48-2988-4d21-837e-01f1459e07c5.jpg?1783914992"
            imageRotation = 180
            artist = "Rovina Cai"
        }
    }

    val Mask = card("Mask") {
        typeLine = "Enchantment — Aura"
        colorIdentity = "W"
        oracleText = "Enchant permanent\nUmbra armor"
        auraTarget = TargetObject(filter = TargetFilter.Permanent)
        keywords(Keyword.UMBRA_ARMOR)

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/b/2/b21b5504-c5ef-4dfc-8219-8db90aca7694.jpg?1783934358"
            artist = "Johannes Voss"
        }
    }

    val SmokeBlessing = card("Smoke Blessing") {
        typeLine = "Enchantment — Aura"
        colorIdentity = "R"
        oracleText = "Enchant creature\nWhen enchanted creature dies, it deals 1 damage to its controller and you create a Treasure token."
        auraTarget = TargetObject(filter = TargetFilter.Creature)

        triggeredAbility {
            trigger = Triggers.attached.dies()
            effect = Effects.DealDamage(
                1, EffectTarget.PlayerRef(Player.TriggeringPlayer),
                damageSource = EffectTarget.TriggeringEntity
            ) then Effects.CreateTreasure()
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/5/e/5eb01bef-8989-4b38-a303-0aafab1b33e5.jpg?1783923718"
            artist = "Uriah Voth"
        }
    }

    /**
     * Settlement — the green Aura enchantment token Preston Garvey, Minuteman creates (Fallout):
     * enchant land and "Enchanted land has '{T}: Add one mana of any color.'" Not a Role.
     */
    val Contract = card("Contract") {
        typeLine = "Enchantment — Aura"
        colorIdentity = "W"
        oracleText = "Enchant creature\n" +
            "Whenever enchanted creature attacks, it gets +2/+0 until end of turn if it's attacking " +
            "one of your opponents. Otherwise, its controller loses 2 life."
        auraTarget = TargetObject(filter = TargetFilter.Creature)

        triggeredAbility {
            trigger = Triggers.attached.attacks()
            effect = Effects.If(
                Conditions.EntityMatches(
                    EffectTarget.TriggeringEntity,
                    GameObjectFilter.Creature.attackingAnOpponent()
                ),
                then = Effects.ModifyStats(2, 0, EffectTarget.TriggeringEntity),
                otherwise = Effects.LoseLife(2, EffectTarget.ControllerOfTriggeringEntity)
            )
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/4/c/4c5e0caa-a043-41de-acbf-cdf3a6b6ab18.jpg?1783903575"
            artist = "Brian Valeza"
        }
    }

    /**
     * Settlement — the green Aura enchantment token Preston Garvey, Minuteman creates (Fallout):
     * enchant land and "Enchanted land has '{T}: Add one mana of any color.'" Not a Role.
     */
    val Settlement = card("Settlement") {
        typeLine = "Enchantment — Aura"
        colorIdentity = "G"
        oracleText = "Enchant land\nEnchanted land has \"{T}: Add one mana of any color.\""

        auraTarget = TargetObject(filter = TargetFilter.Land)

        staticAbility {
            ability = GrantActivatedAbility(
                ability = ActivatedAbility(
                    id = AbilityId.next(),
                    cost = Costs.Tap,
                    effect = Effects.AddAnyColorMana(1),
                    isManaAbility = true,
                    timing = TimingRule.ManaAbility
                )
            )
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/0/2/02789d01-f939-4515-a6e4-db6aff36f893.jpg?1783912044"
            artist = "Mathias Kollros"
        }
    }

    /**
     * Phyrexian — back face of the Incubator token.
     * Colorless 0/0 Phyrexian artifact creature.
     *
     * Art is declared here rather than on `MarchOfTheMachineSet.tokenArt`, because the set-scoped
     * registry is consulted at *creation* time and this face never gets created — a transforming
     * token keeps the image the face it turns to declares. Self-hosted so flipping an Incubator
     * doesn't swap a local image for a Scryfall CDN one.
     */
    val Phyrexian = card("Phyrexian") {
        typeLine = "Artifact Creature — Phyrexian"
        power = 0
        toughness = 0

        metadata {
            imageUri = "/images/tokens/mom-phyrexian.jpeg"
            artist = "Johann Bodin"
        }
    }

    /**
     * Incubator — front face of the Incubator token created by [Effects.Incubate].
     * Colorless artifact with "{2}: Transform this token." Transforms into [Phyrexian].
     *
     * Per CR 701.51b the token is a transforming double-faced permanent. The
     * `+1/+1` counters from "Incubate N" are placed by the [Effects.Incubate] composite,
     * not declared here.
     */
    val Incubator = doubleFacedPermanent(
        frontFace = card("Incubator") {
            typeLine = "Artifact — Incubator"
            oracleText = "{2}: Transform this token."

            activatedAbility {
                cost = Costs.Mana("{2}")
                effect = TransformEffect(EffectTarget.Self)
            }

            metadata {
                imageUri = "https://cards.scryfall.io/normal/front/c/c/cca1decc-90fd-4df8-997e-52f8789032f8.jpg?1682207112"
                artist = "Johann Bodin"
            }
        },
        backFace = Phyrexian
    )

    /**
     * Map token — an artifact with:
     * "{1}, {T}, Sacrifice this artifact: Target creature you control explores.
     *  Activate only as a sorcery."
     */
    val Map = card("Map") {
        typeLine = "Artifact — Map"
        oracleText = "{1}, {T}, Sacrifice this token: Target creature you control explores. Activate only as a sorcery."

        activatedAbility {
            val creature = target(TargetFilter.CreatureYouControl)
            cost = Costs.Composite(
                Costs.Mana("{1}"),
                Costs.Tap,
                Costs.SacrificeSelf
            )
            effect = Effects.Explore(creature)
            timing = TimingRule.SorcerySpeed
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/6/4/64839118-09d2-4645-9d3c-f80755ac781f.jpg?1698873927"
            artist = "Francesca Baerald"
            collectorNumber = "17"
        }
    }

    /**
     * Drone token — a 1/1 colorless artifact creature token with:
     * Flying
     * "This token can block only creatures with flying."
     * Created by Desculpting Blast and other cards.
     */
    val Drone = card("Drone") {
        typeLine = "Artifact Creature — Drone"
        oracleText = "Flying\n" +
            "This token can block only creatures with flying."
        power = 1
        toughness = 1

        keywords(Keyword.FLYING)

        staticAbility {
            ability = CanOnlyBlockCreaturesWith(
                blockerFilter = GameObjectFilter.Creature.withKeyword(Keyword.FLYING)
            )
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/3/f/3fcf8950-117a-4587-8522-79001dffa500.jpg?1752946472"
            artist = "Artur Nakhodkin"
        }
    }

    /**
     * Everywhere — a colorless land token created by Overlord of the Hauntwoods.
     * "This land is a Plains, Island, Swamp, Mountain, and Forest." Per the Scryfall
     * ruling it has the land types Plains/Island/Swamp/Mountain/Forest and the mana
     * ability of each basic land type (so {T} adds {W}, {U}, {B}, {R}, or {G}); it does
     * NOT have the basic supertype. Modeled with all five basic land subtypes on the type
     * line and a single tap-for-any-color mana ability — functionally identical to having
     * each basic land's mana ability.
     */
    val Everywhere = card("Everywhere") {
        typeLine = "Token Land — Plains Island Swamp Mountain Forest"
        oracleText = "({T}: Add {W}, {U}, {B}, {R}, or {G}.)"

        activatedAbility {
            cost = Costs.Tap
            effect = Effects.AddAnyColorMana(1)
            manaAbility = true
            timing = TimingRule.ManaAbility
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/6/b/6b76b7a4-f398-4bb4-833e-97ec0d4e581a.jpg?1726236906"
        }
    }

    /**
     * New Planet — the colorless Planet land token Star Trek's terraforming cards create
     * (Gaseous Anomaly, David and Carol Marcus, Genesis Effect, …): "Token Land — Planet" with
     * "{T}: Add one mana of any color." Planet is a non-basic land type with no intrinsic mana
     * ability, so the ability is written out.
     */
    val NewPlanet = card("New Planet") {
        typeLine = "Token Land — Planet"
        oracleText = "{T}: Add one mana of any color."

        activatedAbility {
            cost = Costs.Tap
            effect = Effects.AddAnyColorMana(1)
            manaAbility = true
            timing = TimingRule.ManaAbility
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/2/1/21d855f7-fd5c-4eb4-b997-a905849806b9.jpg?1793364386"
            artist = "David Frasheski"
        }
    }

    /**
     * Munitions — a colorless artifact token created by Weapons Manufacturing with:
     * "When this token leaves the battlefield, it deals 2 damage to any target."
     */
    val Munitions = card("Munitions") {
        typeLine = "Artifact"
        oracleText = "When this token leaves the battlefield, it deals 2 damage to any target."

        triggeredAbility {
            val anyTarget = target(Targets.Any)
            trigger = Triggers.self.leaves()
            effect = Effects.DealDamage(2, anyTarget)
            description = "When this token leaves the battlefield, it deals 2 damage to any target."
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/a/1/a16f931a-9fa3-45b1-8d54-04b6b5bf7b71.jpg?1756281096"
        }
    }

    /**
     * Mutagen token — a colorless artifact (Teenage Mutant Ninja Turtles) with:
     * "{1}, {T}, Sacrifice this token: Put a +1/+1 counter on target creature.
     *  Activate only as a sorcery."
     *
     * Same shape as the [Map] token (mana + tap + sacrifice-self, sorcery-speed,
     * single creature target), but places a +1/+1 counter instead of an explore.
     */
    val Mutagen = card("Mutagen") {
        typeLine = "Artifact — Mutagen"
        oracleText = "{1}, {T}, Sacrifice this token: Put a +1/+1 counter on target creature. Activate only as a sorcery."

        activatedAbility {
            val creature = target(TargetFilter.Creature)
            cost = Costs.Composite(
                Costs.Mana("{1}"),
                Costs.Tap,
                Costs.SacrificeSelf
            )
            effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, creature)
            timing = TimingRule.SorcerySpeed
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/6/5/6559c423-449c-4e8e-8384-3ce78183e317.jpg?1760102885"
        }
    }

    /**
     * Frog token — a vanilla 1/1 green creature (Quina, Qu Gourmet).
     *
     * Its green color comes from a color indicator (CR 204), stored here via the
     * `colorIdentity` DSL setter → `colorIdentityOverride`. Tokens have no mana cost,
     * so the token-creation executors read the override for the printed color (a plain
     * `CardDefinition.colors` would be empty/colorless without a mana cost).
     */
    val Frog = card("Frog") {
        typeLine = "Creature — Frog"
        colorIdentity = "G"
        power = 1
        toughness = 1

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/e/3/e3c84944-23b8-40d7-9b25-c746b08b4dc4.jpg?1748704089"
            artist = "Daniel Correia"
        }
    }

    /**
     * Squirrel token — a vanilla 1/1 green creature (Chatterfang, Squirrel General's "plus that
     * many 1/1 green Squirrel creature tokens"). Green from its color indicator, like [Frog].
     */
    val Squirrel = card("Squirrel") {
        typeLine = "Creature — Squirrel"
        colorIdentity = "G"
        power = 1
        toughness = 1

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/5/a/5a6ec62e-0e9b-4312-bfe8-cc85d76fd9e0.jpg?1721425294"
        }
    }

    /**
     * Soldier token — a vanilla 1/1 white creature (Queen Allenal of Ruadach's "those tokens plus a
     * 1/1 white Soldier creature token"). White from its color indicator, like [Frog]. Registered
     * under the plain name "Soldier"; ordinary `Effects.CreateToken` Soldiers mint `token:Soldier`
     * ids, so they never resolve to this definition.
     */
    val Soldier = card("Soldier") {
        typeLine = "Creature — Soldier"
        colorIdentity = "W"
        power = 1
        toughness = 1

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/8/c/8c4b0257-2ca5-4015-9d63-d7cf6e87ab9d.jpg?1783921132"
            artist = "Justine Cruz"
        }
    }

    /**
     * Vehicle token — the 3/2 colorless Vehicle artifact token with crew 1 that Aetherdrift's
     * Pilots hand out (Mu Yanling, Wind Rider; Chandra, Spark Hunter; …).
     *
     * A *noncreature* artifact, like the printed token: it has power and toughness but no Creature
     * card type, so it can't attack or block until something crews it. Crew is the ordinary
     * [KeywordAbility.crew] keyword, so it goes through the same crew path as a printed Vehicle.
     */
    val Vehicle = card("Vehicle") {
        typeLine = "Artifact — Vehicle"
        oracleText = "Crew 1"
        power = 3
        toughness = 2

        keywordAbility(KeywordAbility.crew(1))

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/a/3/a3803365-ed78-409f-8ca5-7aa3634faf76.jpg?1783907677"
        }
    }

    val TheBlackjack = card("The Blackjack") {
        typeLine = "Legendary Artifact — Vehicle"
        oracleText = "Flying, crew 2"
        power = 3
        toughness = 3

        keywords(Keyword.FLYING)
        keywordAbility(KeywordAbility.crew(2))

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/a/f/af39ce29-47bb-42bf-8d3d-224bdce96a83.jpg?1783906141"
        }
    }

    /** Stridehangar Automaton adds this token once per artifact token creation event. */
    val Thopter = card("Thopter") {
        typeLine = "Artifact Creature — Thopter"
        oracleText = "Flying"
        power = 1
        toughness = 1
        keywords(Keyword.FLYING)

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/7/8/78e52380-13a1-44fe-b762-e71261cac3d0.jpg?1738355254"
        }
    }

    /** The creating effect sets this Vehicle's base stats to the amount of energy paid. */
    val NalaarAetherjet = card("Nalaar Aetherjet") {
        typeLine = "Artifact — Vehicle"
        oracleText = "Flying\nCrew 2"
        keywords(Keyword.FLYING)
        keywordAbility(KeywordAbility.crew(2))

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/8/f/8f712a61-12c3-4d8e-93be-2b00dce4acbc.jpg?1783907669"
            artist = "Victor Sales"
        }
    }

    /**
     * Zeppelin — the 5/5 colorless Vehicle artifact token with flying and crew 3 that Lita,
     * Mechanical Engineer (Jumpstart 2022) makes.
     *
     * Same shape as [Vehicle]: a *noncreature* artifact with power and toughness until crewed, its
     * crew the ordinary [KeywordAbility.crew] keyword. Registered here because the token is *named*
     * and carries crew, which the engine reads off the registered definition.
     *
     * Scryfall has no Zeppelin token printing (Jumpstart 2022 has no `tj22` token set), so the art
     * is a stand-in: the generic Aetherdrift Vehicle token.
     */
    val Zeppelin = card("Zeppelin") {
        typeLine = "Artifact — Vehicle"
        oracleText = "Flying\n" +
            "Crew 3"
        power = 5
        toughness = 5

        keywords(Keyword.FLYING)
        keywordAbility(KeywordAbility.crew(3))

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/a/3/a3803365-ed78-409f-8ca5-7aa3634faf76.jpg?1783907677"
        }
    }

    /**
     * The Void — the legendary 5/5 black Horror Villain token that The Sentry, Golden Guardian
     * hands to an opponent (Marvel Super Heroes).
     *
     * Registered here rather than minted inline because it is a *named* token carrying abilities:
     * flying, indestructible, and "The Void attacks each combat if able." The last is the ordinary
     * [MustAttack] static over `GroupFilter.source()` — the same wiring printed cards like Zurgo
     * Helmsmasher use — so the combat legality checker enforces it for free. Its black color comes
     * from a color indicator (CR 204), stored via `colorIdentity`, since tokens have no mana cost.
     */
    val TheVoid = card("The Void") {
        typeLine = "Legendary Creature — Horror Villain"
        colorIdentity = "B"
        power = 5
        toughness = 5
        oracleText = "Flying, indestructible\nThe Void attacks each combat if able."

        keywords(Keyword.FLYING, Keyword.INDESTRUCTIBLE)

        staticAbility {
            ability = MustAttack()
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/d/6/d656b085-fb86-4d2f-a4fc-b65f6ed9f001.jpg?1783902802"
            artist = "Lixin Yin"
        }
    }

    /**
     * Redwing — the legendary 1/1 blue Bird Scout token created by Falcon, Winged Wonder
     * (Marvel Super Heroes).
     *
     * Named token with an embedded attack trigger, so it needs a registered definition: the
     * trigger detector resolves a token's abilities through the CardRegistry by its
     * `cardDefinitionId`, which the predefined-token executor sets to the token's name.
     */
    val Redwing = card("Redwing") {
        typeLine = "Legendary Creature — Bird Scout"
        colorIdentity = "U"
        power = 1
        toughness = 1
        oracleText = "Flying\nWhenever Redwing attacks, surveil 1."

        keywords(Keyword.FLYING)

        triggeredAbility {
            trigger = Triggers.self.attacks()
            effect = Patterns.Library.surveil(1)
            description = "Whenever Redwing attacks, surveil 1."
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/9/0/905bbfdf-17c4-4493-a842-3112947d8e13.jpg?1783902803"
            artist = "Leesha Hannigan"
        }
    }

    /**
     * Doombot — the 3/3 colorless Robot Villain artifact creature token named by Doctor Doom
     * (Marvel Super Heroes). No abilities; registered so the name and artifact-creature type line
     * come from one canonical definition rather than being re-spelled at each creation site.
     */
    val Doombot = card("Doombot") {
        typeLine = "Artifact Creature — Robot Villain"
        power = 3
        toughness = 3

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/4/5/452680b5-5032-413a-bb5a-3fc8cfe88be9.jpg?1783902799"
            artist = "L J Koh"
        }
    }

    /**
     * Zabu — the legendary 2/2 green Cat token created by Ka-Zar of the Savage Land
     * (Marvel Super Heroes).
     *
     * Named token carrying its own landfall trigger, so it needs a registered definition: the
     * trigger detector resolves a token's abilities through the CardRegistry by its
     * `cardDefinitionId`, which the predefined-token executor sets to the token's name. Green
     * comes from a color indicator (CR 204) via `colorIdentity`, since tokens have no mana cost.
     */
    val Zabu = card("Zabu") {
        typeLine = "Legendary Creature — Cat"
        colorIdentity = "G"
        power = 2
        toughness = 2
        oracleText = "Landfall — Whenever a land you control enters, put a +1/+1 counter on Zabu."

        triggeredAbility {
            trigger = Triggers.a(GameObjectFilter.Land.youControl()).enters()
            effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
            description = "Landfall — Whenever a land you control enters, put a +1/+1 counter on Zabu."
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/8/f/8ff55043-379e-400c-9847-30b75e4a1322.jpg?1783902799"
            artist = "Rhonda Libbey"
        }
    }

    /**
     * Moloid — the 1/1 green Minion token created by Mole Man, Moloid Master
     * (Marvel Super Heroes).
     *
     * Named token with an embedded attack trigger ("you may mill a card"), so it is registered
     * here rather than minted inline. Green comes from a color indicator (CR 204).
     */
    val Moloid = card("Moloid") {
        typeLine = "Creature — Minion"
        colorIdentity = "G"
        power = 1
        toughness = 1
        oracleText = "Whenever this token attacks, you may mill a card."

        triggeredAbility {
            trigger = Triggers.self.attacks()
            effect = Effects.May(Patterns.Library.mill(1))
            description = "Whenever this token attacks, you may mill a card."
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/5/7/57bcf5f4-da1e-4b6a-85ef-aad91d2276cf.jpg?1783902803"
            artist = "Genel Jumalon"
        }
    }

    /**
     * Galactus — the legendary 16/16 black Elder Alien token created by chapter IV of
     * The Coming of Galactus (Marvel Super Heroes).
     *
     * Named token with flying, trample, and its own attack trigger, so it needs a registered
     * definition. Black comes from a color indicator (CR 204) via `colorIdentity`.
     */
    val Galactus = card("Galactus") {
        typeLine = "Legendary Creature — Elder Alien"
        colorIdentity = "B"
        power = 16
        toughness = 16
        oracleText = "Flying, trample\nWhenever Galactus attacks, destroy target land."

        keywords(Keyword.FLYING, Keyword.TRAMPLE)

        triggeredAbility {
            trigger = Triggers.self.attacks()
            val land = target(TargetFilter.Land)
            effect = Effects.Destroy(land)
            description = "Whenever Galactus attacks, destroy target land."
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/d/9/d911f8c6-88a5-4f66-a400-4df72b49c351.jpg?1783902803"
            artist = "Justyna Dura"
        }
    }

    /**
     * Sturdy Shield — the colorless Equipment artifact token created by U.S.Agent, John Walker
     * (Marvel Super Heroes): "Equipped creature gets +1/+2" and equip {2}.
     *
     * Same shape as [Sword], with a different name, art, and toughness bonus.
     */
    val SturdyShield = card("Sturdy Shield") {
        typeLine = "Artifact — Equipment"
        oracleText = "Equipped creature gets +1/+2.\nEquip {2}"

        staticAbility {
            ability = ModifyStats(+1, +2, Filters.EquippedCreature)
        }

        equipAbility("{2}")

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/d/a/da23a10f-7ac6-4cdc-a35c-ef6bba6b6b6f.jpg?1783902798"
            artist = "Svetlin Velinov"
        }
    }

    /**
     * Axe — the colorless Equipment artifact token created by Iron Hills Blacksmith (The Hobbit):
     * "Equipped creature gets +1/+0" and equip {2}.
     *
     * Same shape as [Sword] and [SturdyShield], with a different name, art, and stat bonus.
     */
    val Axe = card("Axe") {
        typeLine = "Artifact — Equipment"
        oracleText = "Equipped creature gets +1/+0.\nEquip {2}"

        staticAbility {
            ability = ModifyStats(+1, 0, Filters.EquippedCreature)
        }

        equipAbility("{2}")

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/6/f/6f7a3999-e341-43bb-9b8f-6c1a05b98906.jpg?1785497989"
            artist = "Nathaniel Himawan"
        }
    }

    /**
     * Wasteland Survival Guide — the colorless Book Equipment artifact token created by Moira
     * Brown, Guide Author (Fallout): "Equipped creature gets +1/+1 for each quest counter among
     * permanents you control" and equip {1}.
     *
     * The bonus is a continuously recomputed Layer 7c amount ([GrantDynamicStats]) over every
     * quest counter on permanents the token's controller controls — the same count Overseer of
     * Vault 76 reads. The Book subtype comes from Moira's Oracle text.
     */
    val WastelandSurvivalGuide = card("Wasteland Survival Guide") {
        typeLine = "Artifact — Book Equipment"
        oracleText = "Equipped creature gets +1/+1 for each quest counter among permanents you control.\nEquip {1}"

        staticAbility {
            val quests = DynamicAmounts.battlefield(Player.You).totalCounters(CounterType.QUEST)
            ability = GrantDynamicStats(Filters.EquippedCreature, quests, quests)
        }

        equipAbility("{1}")

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/a/d/ad073c87-42f2-45f0-9613-2cdbd0abf719.jpg?1783912040"
            artist = "Sergio Cosmai"
        }
    }

    /**
     * Pest token — the 1/1 black **and** green Pest with "When this creature dies, you gain 1
     * life." that Strixhaven's Witherbloom cards hand out (Hunt for Specimens, Pest Summoning,
     * Sedgemoor Witch, …).
     *
     * A predefined token rather than an inline one because it is a *named* token carrying its own
     * triggered ability, and because a dozen-odd STX cards mint the identical body — the registry
     * is what keeps them from each re-declaring the dies trigger.
     *
     * Its two colors come from a color indicator (CR 204), stored via the `colorIdentity` DSL
     * setter → `colorIdentityOverride`: a token has no mana cost, so a bare `colors` would read
     * colorless.
     */
    val Pest = card("Pest") {
        typeLine = "Creature — Pest"
        oracleText = "When this token dies, you gain 1 life."
        colorIdentity = "BG"
        power = 1
        toughness = 1

        triggeredAbility {
            trigger = Triggers.self.dies()
            effect = Effects.GainLife(1)
            description = "When this creature dies, you gain 1 life."
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/d/0/d0ddbe3e-4a66-494d-9304-7471232549bf.jpg?1783927190"
            artist = "Ilse Gort"
        }
    }

    /**
     * Phyrexian Mite token — the 1/1 colorless Phyrexian Mite artifact creature with toxic 1 and
     * "This token can't block." that Phyrexia: All Will Be One hands out (Basilica Shepherd, Charge
     * of the Mites, Mirrex, White Sun's Twilight, …).
     *
     * Predefined rather than inline because the body carries a numeric keyword (toxic 1) and a
     * static ability, and a dozen-odd cards mint the identical token. Its toxic is printed, so the
     * token gets the same `ToxicComponent` a card with printed toxic does — "creatures you control
     * with toxic" sees it and its combat damage gives poison counters.
     */
    val PhyrexianMite = card("Phyrexian Mite") {
        typeLine = "Artifact Creature — Phyrexian Mite"
        power = 1
        toughness = 1
        oracleText = "Toxic 1\nThis creature can't block."

        keywordAbility(KeywordAbility.toxic(1))

        staticAbility {
            ability = CantBlock()
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/9/6/96ec91a9-659a-455f-98e0-cd30b6c6c2a4.jpg?1783918166"
            artist = "Oriana Menendez"
        }
    }

    /**
     * Jace — the blue Jace planeswalker token created by empower Jace (CR 701.71a, Reality
     * Fracture). Not legendary, and it enters with 0 loyalty: CR 701.71a creates it "with 0
     * loyalty" and the same keyword action then puts N loyalty counters on it, so the recipe
     * ([com.wingedsheep.sdk.dsl.MechanicPatterns.empowerJace]) never leaves it at zero between
     * state-based-action checks unless N is 0.
     *
     * Registered so its loyalty abilities resolve through the CardRegistry by the token's
     * `cardDefinitionId`, and so the client can render its loyalty menu from [oracleText].
     */
    val Jace = card("Jace") {
        typeLine = "Planeswalker — Jace"
        colorIdentity = "U"
        startingLoyalty = 0
        oracleText = "−1: Surveil 1.\n−3: Draw a card."

        loyaltyAbility(-1) {
            effect = Patterns.Library.surveil(1)
        }

        loyaltyAbility(-3) {
            effect = Effects.DrawCards(1)
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/8/d/8d1e424f-6407-4f8c-bed2-eaf148237c81.jpg?1789738324"
            artist = "Manuel Castañón"
        }
    }

    /**
     * Heartwood — the red and green artifact token of Reality Fracture:
     * "{T}: Add {R} or {G}." Its colors come from its color indicator (CR 204), carried as
     * [colorIdentity], the same way the blue [Jace] token's are.
     */
    val Heartwood = card("Heartwood") {
        typeLine = "Artifact — Heartwood"
        colorIdentity = "RG"
        oracleText = "{T}: Add {R} or {G}."

        activatedAbility {
            cost = Costs.Tap
            effect = Effects.AddMana(Color.RED)
            manaAbility = true
        }

        activatedAbility {
            cost = Costs.Tap
            effect = Effects.AddMana(Color.GREEN)
            manaAbility = true
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/e/b/eb4bf635-04d7-4994-9f70-4ff573a767e7.jpg?1789966278"
            artist = "Tianxing Xu"
        }
    }

    /**
     * Lotus — the colorless artifact token of Reality Fracture (Kwia Vigorbloom):
     * "{T}, Sacrifice this token: Add three mana of any one color." A token Black Lotus; it has
     * no subtype, only the name.
     */
    val Lotus = card("Lotus") {
        typeLine = "Artifact"
        oracleText = "{T}, Sacrifice this token: Add three mana of any one color."

        activatedAbility {
            cost = Costs.Composite(Costs.Tap, Costs.SacrificeSelf)
            effect = Effects.AddAnyColorMana(3)
            manaAbility = true
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/c/5/c59b7223-00a9-4c0d-896d-1cd463860c40.jpg?1789734772"
            artist = "Alex V. Ngo"
        }
    }

    /**
     * Forest Tentacle — the 3/3 green land creature token of Reality Fracture (Verdant Kraken).
     * Its "{T}: Add {G}." is the intrinsic mana ability of the Forest land type (CR 305.6), which
     * the engine derives from the subtype, so the definition declares no ability of its own. Being
     * a creature, it can't tap for mana until it has been under its controller's control since
     * their most recent turn began (CR 302.6).
     */
    val ForestTentacle = card("Forest Tentacle") {
        typeLine = "Land Creature — Forest Tentacle"
        colorIdentity = "G"
        power = 3
        toughness = 3
        oracleText = "{T}: Add {G}."

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/f/c/fc924972-5014-45d1-9676-6a76d862b205.jpg"
        }
    }

    /**
     * A green 1/1 Forest Dryad land creature token. The Forest subtype supplies its mana
     * ability; being a creature makes that tap ability subject to summoning sickness.
     */
    val ForestDryad = card("Forest Dryad") {
        typeLine = "Land Creature — Forest Dryad"
        colorIdentity = "G"
        power = 1
        toughness = 1
        oracleText = "{T}: Add {G}."

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/7/4/74de70f2-93b6-4fc5-8c4d-464f880d3c54.jpg?1783919910"
            artist = "Donato Giancola"
        }
    }

    /**
     * Powerstone token — The Brothers' War's colorless artifact token:
     * "{T}: Add {C}. This mana can't be spent to cast a nonartifact spell."
     *
     * The restriction is negative ([ManaRestriction.CannotCastSpellsOtherThan]), so the mana still
     * pays for activated abilities, ward and other non-cast costs — only a nonartifact spell is
     * refused. Most cards create it tapped (`Effects.CreatePowerstone(tapped = true)`).
     */
    val Powerstone = card("Powerstone") {
        typeLine = "Artifact — Powerstone"
        oracleText = "{T}: Add {C}. This mana can't be spent to cast a nonartifact spell."

        activatedAbility {
            cost = Costs.Tap
            effect = Effects.AddColorlessMana(
                1,
                restriction = ManaRestriction.CannotCastSpellsOtherThan(setOf(CardType.ARTIFACT)),
            )
            manaAbility = true
            description = "{T}: Add {C}. This mana can't be spent to cast a nonartifact spell."
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/d/4/d45fe4b6-aeaf-4f84-b660-c7b482ed8512.jpg?1783919908"
        }
    }

    /** Scrap is also the name of an instant, so the token uses a distinct lookup key. */
    val ScrapToken = card("Scrap Token") {
        typeLine = "Artifact"
        metadata {
            artist = "Drew Tucker"
            imageUri = "https://cards.scryfall.io/normal/front/f/3/f36fdf0d-035d-4313-87f5-4a2502a20518.jpg?1783919915"
        }
    }

    val Vibranium = card("Vibranium") {
        typeLine = "Artifact — Vibranium"
        keywords(Keyword.INDESTRUCTIBLE)
        oracleText = "Indestructible\n{T}: Add {C}. This mana can't be spent to cast a nonartifact spell."

        activatedAbility {
            cost = Costs.Tap
            effect = Effects.AddColorlessMana(
                1,
                restriction = ManaRestriction.CannotCastSpellsOtherThan(setOf(CardType.ARTIFACT)),
            )
            manaAbility = true
            description = "{T}: Add {C}. This mana can't be spent to cast a nonartifact spell."
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/2/5/252ff4c7-758e-4ceb-aed1-ef15a94e245e.jpg?1783902805"
        }
    }

    /**
     * Icy Manalith — the colorless snow artifact token with "{T}: Add one mana of any color."
     * Created by Svella, Ice Shaper. Being snow, the mana it makes is snow mana.
     */
    val IcyManalith = card("Icy Manalith") {
        typeLine = "Snow Artifact"
        oracleText = "{T}: Add one mana of any color."

        activatedAbility {
            cost = Costs.Tap
            effect = Effects.AddAnyColorMana(1)
            manaAbility = true
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/3/d/3db39e3b-fad4-4c9b-911f-69883ac7e0e1.jpg?1783928078"
        }
    }

    /**
     * Replicated Ring — the colorless snow artifact token with "{T}: Add one mana of any color."
     * Created eight at a time by Replicating Ring. Being snow, the mana it makes is snow mana.
     */
    val ReplicatedRing = card("Replicated Ring") {
        typeLine = "Snow Artifact"
        oracleText = "{T}: Add one mana of any color."

        activatedAbility {
            cost = Costs.Tap
            effect = Effects.AddAnyColorMana(1)
            manaAbility = true
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/b/3/b3ce1236-ec2f-4cd1-9701-ba6ead74c220.jpg?1783928077"
        }
    }

    /**
     * Feather — a red artifact token with "{1}, Sacrifice Feather: Return target Phoenix card from
     * your graveyard to the battlefield tapped." Created by Everquill Phoenix when it mutates.
     * Red from its color indicator (CR 204), like [Frog].
     */
    val Feather = card("Feather") {
        typeLine = "Artifact"
        colorIdentity = "R"
        oracleText = "{1}, Sacrifice Feather: Return target Phoenix card from your graveyard to the battlefield tapped."

        activatedAbility {
            val phoenix = target(
                TargetFilter(GameObjectFilter.Any.withSubtype("Phoenix").ownedByYou(), zone = Zone.GRAVEYARD)
            )
            cost = Costs.Composite(Costs.Mana("{1}"), Costs.SacrificeSelf)
            effect = Effects.PutOntoBattlefield(phoenix, tapped = true)
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/a/9/a9cc7c63-5d13-4fd6-af9d-4a26c2bab8e6.jpg?1783930943"
            artist = "Lie Setiawan"
        }
    }

    /**
     * Land Mine — a colorless artifact token with "{R}, Sacrifice this token: This token deals 2
     * damage to target attacking creature without flying." Created by Goblin Kaboomist (M15).
     */
    val LandMine = card("Land Mine") {
        typeLine = "Artifact"
        oracleText = "{R}, Sacrifice this token: This token deals 2 damage to target attacking creature without flying."

        activatedAbility {
            cost = Costs.Composite(Costs.Mana("{R}"), Costs.SacrificeSelf)
            val attacker = target(TargetFilter.Creature.withoutKeyword(Keyword.FLYING).attacking())
            effect = Effects.DealDamage(2, attacker)
            description = "{R}, Sacrifice this token: This token deals 2 damage to target attacking creature without flying."
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/3/0/30093c6e-505e-4902-b535-707e364059b4.jpg?1783939138"
            artist = "Kev Walker"
        }
    }

    val VolosJournal = card("Volo's Journal") {
        typeLine = "Legendary Artifact — Book"
        oracleText = "Hexproof\nWhenever you cast a creature spell, note one of its creature types that hasn't been noted for this artifact."

        keywords(Keyword.HEXPROOF)
        triggeredAbility {
            trigger = Triggers.you.casts(GameObjectFilter.Creature)
            effect = Effects.NoteCreatureType(amongTypesOf = EffectTarget.TriggeringEntity)
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/7/f/7f0fe7c9-b0ab-4d48-94d0-99e7bee0c0de.jpg?1783922318"
        }
    }

    /**
     * Tamiyo's Notebook — a legendary colorless Book artifact token with
     * "Spells you cast cost {2} less to cast" and "{T}: Draw a card."
     * Created by Tamiyo, Compleated Sage's −7.
     */
    val TamiyosNotebook = card("Tamiyo's Notebook") {
        typeLine = "Legendary Artifact — Book"
        oracleText = "Spells you cast cost {2} less to cast.\n{T}: Draw a card."

        staticAbility {
            ability = ModifySpellCost(
                target = SpellCostTarget.YouCast(GameObjectFilter.Any),
                modification = CostModification.ReduceGeneric(2),
            )
        }

        activatedAbility {
            cost = Costs.Tap
            effect = Effects.DrawCards(1)
        }

        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/9/9/992cb1e0-e846-4710-b49e-a748e4ebffa5.jpg?1783923709"
        }
    }

    /**
     * All predefined token definitions.
     * Register these in the CardRegistry so token abilities are resolved.
     */
    val Junk = card("Junk") {
        typeLine = "Artifact — Junk"
        oracleText = "{T}, Sacrifice this token: Exile the top card of your library. You may play that card this turn. Activate only as a sorcery."
        activatedAbility {
            description = "Exile the top card of your library. You may play it this turn."
            cost = Costs.Composite(Costs.Tap, Costs.SacrificeSelf)
            effect = Patterns.Exile.impulse()
            timing = TimingRule.SorcerySpeed
        }
        metadata {
            imageUri = "https://cards.scryfall.io/normal/front/6/2/62c4a6f6-6425-4c0c-b35a-880fcab42aad.jpg?1783912041"
            artist = "Justine Cruz"
        }
    }

'    val ForestDryad = card("Forest Dryad") {
        typeLine = "Land Creature — Forest Dryad"
        colorIdentity = "G"
        power = 1
        toughness = 1
        oracleText = "({T}: Add {G}.)"
    }

    val Sanctum = card("Sanctum") {
        typeLine = "Land"
        oracleText = "{T}: Add one mana of any color."
        activatedAbility {
            cost = Costs.Tap
            manaAbility = true
            effect = Effects.AddAnyColorMana()
        }
    }

    val SeleniasCurse = card("Selenia's Curse") {
        typeLine = "Legendary Enchantment — Aura Curse"
        colorIdentity = "B"
        oracleText = "Enchant player\nIf enchanted player would lose life, they lose twice that much life instead."
        auraTarget = Targets.Player
        replacementEffect(
            com.wingedsheep.sdk.scripting.ModifyLifeLoss(
                multiplier = 2,
                appliesTo = com.wingedsheep.sdk.scripting.EventPattern.LifeLossEvent(player = Player.EnchantedPlayer)
            )
        )
    }

    val allTokens: List<CardDefinition> = listOf(
        ForestDryad,
        Sanctum,
        SeleniasCurse,
        Junk,
        EldraziSpawn,
        Treasure,
        Meteorite,
        Food,
        Banana,
        Blood,
        Clue,
        Shard,
        Lander,
        JustOneGlass,
        Map,
        Rock,
        Sword,
        StoneforgedBlade,
        NeurofluxHeirloom,
        Cragflame,
        IcingdeathFrostTongue,
        Mutavault,
        SorcererRole,
        MonsterRole,
        VirtuousRole,
        MarkOfTheRani,
        RoyalRole,
        CursedRole,
        WickedRole,
        YoungHeroRole,
        Mask,
        SmokeBlessing,
        Contract,
        Settlement,
        Incubator,
        Drone,
        Everywhere,
        NewPlanet,
        Munitions,
        Mutagen,
        Frog,
        Squirrel,
        Soldier,
        Pest,
        PhyrexianMite,
        Vehicle,
        TheBlackjack,
        Thopter,
        NalaarAetherjet,
        Zeppelin,
        TheVoid,
        Redwing,
        Doombot,
        Zabu,
        Moloid,
        Galactus,
        SturdyShield,
        Axe,
        WastelandSurvivalGuide,
        Jace,
        Heartwood,
        Lotus,
        ForestTentacle,
        ForestDryad,
        Powerstone,
        ScrapToken,
        Vibranium,
        IcyManalith,
        ReplicatedRing,
        TamiyosNotebook,
        VolosJournal,
        Feather,
        LandMine,
        Gold,
        EtheriumCell
    )
}
